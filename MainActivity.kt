package com.example.dompetku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

private val Blue=Color(0xFF3457D5); private val Navy=Color(0xFF172554)
private val Green=Color(0xFF159B72); private val Red=Color(0xFFE15B64)
private val Bg=Color(0xFFF5F7FB); private val Ink=Color(0xFF1E293B); private val Muted=Color(0xFF64748B)
data class Tx(val id:Long,val title:String,val amount:Long,val type:String,val category:String,val date:Long)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val prefs=getSharedPreferences("dompetku",MODE_PRIVATE)
  setContent {
   val data=remember { mutableStateListOf<Tx>().apply {
    val a=try{JSONArray(prefs.getString("tx","[]"))}catch(_:Exception){JSONArray()}
    for(i in 0 until a.length()){val o=a.optJSONObject(i)?:continue;add(Tx(o.optLong("id"),o.optString("title"),o.optLong("amount"),o.optString("type"),o.optString("category"),o.optLong("date")))}
   }}
   fun save(){val a=JSONArray();data.forEach{a.put(JSONObject().put("id",it.id).put("title",it.title).put("amount",it.amount).put("type",it.type).put("category",it.category).put("date",it.date))};prefs.edit().putString("tx",a.toString()).apply()}
   MaterialTheme(colorScheme=lightColorScheme(primary=Blue,background=Bg,surface=Color.White)){App(data,::save,prefs)}
  }
 }
}

@Composable fun App(data:MutableList<Tx>,save:()->Unit,prefs:android.content.SharedPreferences){
 var cookBudget by remember { mutableLongStateOf(prefs.getLong("cookBudget",1500000L)) }
 var freeBudget by remember { mutableLongStateOf(prefs.getLong("freeBudget",750000L)) }
 var lockedSavings by remember { mutableLongStateOf(prefs.getLong("lockedSavings",0L)) }
 var pin by remember { mutableStateOf(prefs.getString("savingsPin", "") ?: "") }
 var tab by remember{mutableIntStateOf(0)};var adding by remember{mutableStateOf(false)}
 var month by remember{mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH))}
 var year by remember{mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR))}
 val monthly=data.filter{val c=Calendar.getInstance().apply{timeInMillis=it.date};c.get(Calendar.MONTH)==month&&c.get(Calendar.YEAR)==year}
 val inc=monthly.filter{it.type=="Pemasukan"}.sumOf{it.amount};val exp=monthly.filter{it.type=="Pengeluaran"}.sumOf{it.amount}
 val balance=data.sumOf{if(it.type=="Pemasukan")it.amount else -it.amount}
 Scaffold(containerColor=Bg,bottomBar={NavigationBar(containerColor=Color.White){
  NavigationBarItem(tab==0,{tab=0},{Icon(Icons.Default.Home,null)},label={Text("Beranda")})
  NavigationBarItem(tab==1,{tab=1},{Icon(Icons.Default.ReceiptLong,null)},label={Text("Riwayat")})
  NavigationBarItem(tab==2,{tab=2},{Icon(Icons.Default.Assessment,null)},label={Text("Laporan")})
  NavigationBarItem(tab==3,{tab=3},{Icon(Icons.Default.Savings,null)},label={Text("Anggaran")})
 }},floatingActionButton={FloatingActionButton(onClick={adding=true},containerColor=Blue,contentColor=Color.White){Icon(Icons.Default.Add,"Tambah")}}){p->
  Column(Modifier.fillMaxSize().padding(p).padding(horizontal=18.dp)){
   Spacer(Modifier.height(18.dp));Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Halo! 👋",color=Muted);Text("DompetKu",fontSize=26.sp,fontWeight=FontWeight.Bold,color=Navy)};Icon(Icons.Default.AccountBalanceWallet,null,tint=Blue,modifier=Modifier.size(30.dp))}
   Spacer(Modifier.height(16.dp))
   when(tab){
    0->{
     Text("Total saldo",color=Muted)
     Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(20.dp)){
      Text("Saldo keseluruhan",color=Color.LightGray);Text(rp(balance),fontSize=29.sp,fontWeight=FontWeight.Bold,color=Color.White)
      Spacer(Modifier.height(15.dp));Row{Mini("Pemasukan bulan ini",inc,Green,Modifier.weight(1f));Spacer(Modifier.width(8.dp));Mini("Pengeluaran bulan ini",exp,Color(0xFFFF9298),Modifier.weight(1f))}
     }}
     Spacer(Modifier.height(18.dp));Text("Transaksi terbaru",fontSize=18.sp,fontWeight=FontWeight.Bold,color=Ink);Spacer(Modifier.height(8.dp))
     TransactionList(data.sortedByDescending{it.date}.take(10),{data.remove(it);save()})
    }
    1->{Text("Riwayat transaksi",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Ink);Text("${data.size} transaksi tersimpan",color=Muted);Spacer(Modifier.height(10.dp));TransactionList(data.sortedByDescending{it.date},{data.remove(it);save()})}
    2->{
     Text("Laporan bulanan",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Ink);Spacer(Modifier.height(8.dp))
     Row(verticalAlignment=Alignment.CenterVertically){var open by remember{mutableStateOf(false)}
      Box(Modifier.weight(1f)){OutlinedButton(onClick={open=true},modifier=Modifier.fillMaxWidth()){Text(monthName(month))};DropdownMenu(open,{open=false}){(0..11).forEach{m->DropdownMenuItem(text={Text(monthName(m))},onClick={month=m;open=false})}}}
      OutlinedButton(onClick={year--}){Text("−")};Text("$year",Modifier.padding(horizontal=8.dp),fontWeight=FontWeight.Bold);OutlinedButton(onClick={year++}){Text("+")}
     }
     Spacer(Modifier.height(12.dp));Row{Tile("Pemasukan",inc,Green,Modifier.weight(1f));Spacer(Modifier.width(8.dp));Tile("Pengeluaran",exp,Red,Modifier.weight(1f))}
     Spacer(Modifier.height(18.dp));Text("Pengeluaran per kategori",fontSize=17.sp,fontWeight=FontWeight.Bold,color=Ink)
     val groups=monthly.filter{it.type=="Pengeluaran"}.groupBy{it.category}.mapValues{e->e.value.sumOf{it.amount}}.toList().sortedByDescending{it.second}
     if(groups.isEmpty())Text("Belum ada data bulan ini.",color=Muted)
     groups.forEach{(cat,v)->Column(Modifier.padding(vertical=7.dp)){Row{Text(cat,Modifier.weight(1f),color=Ink);Text(rp(v),fontWeight=FontWeight.SemiBold)};Box(Modifier.fillMaxWidth().height(8.dp).background(Color(0xFFE6EAF2),CircleShape)){Box(Modifier.fillMaxWidth(if(exp==0L)0f else (v.toFloat()/exp).coerceIn(0f,1f)).fillMaxHeight().background(Blue,CircleShape))}}}
     Spacer(Modifier.height(12.dp));Text("${monthly.size} transaksi • Selisih ${rp(inc-exp)}",color=Muted)
    }
    else->{
     BudgetScreen(data,cookBudget,freeBudget,lockedSavings,pin,
      {cookBudget=it;prefs.edit().putLong("cookBudget",it).apply()},
      {freeBudget=it;prefs.edit().putLong("freeBudget",it).apply()},
      {lockedSavings=it;prefs.edit().putLong("lockedSavings",it).apply()},
      {pin=it;prefs.edit().putString("savingsPin",it).apply()})
    }
   }
  }
 }
 if(adding)AddDialog({adding=false}){data.add(it);save();adding=false}
}

@Composable fun Mini(label:String,v:Long,c:Color,m:Modifier){Column(m.background(Color.White.copy(alpha=.1f),RoundedCornerShape(13.dp)).padding(10.dp)){Text(label,color=Color.LightGray,fontSize=11.sp);Text(rp(v),color=c,fontWeight=FontWeight.Bold,fontSize=14.sp)}}
@Composable fun Tile(label:String,v:Long,c:Color,m:Modifier){Card(m,colors=CardDefaults.cardColors(containerColor=Color.White)){Column(Modifier.padding(13.dp)){Text(label,color=Muted,fontSize=12.sp);Text(rp(v),color=c,fontWeight=FontWeight.Bold)}}}
@Composable fun TransactionList(list:List<Tx>,delete:(Tx)->Unit){
 if(list.isEmpty())Column(Modifier.fillMaxWidth().padding(top=55.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("💸",fontSize=38.sp);Text("Belum ada transaksi",fontWeight=FontWeight.SemiBold);Text("Tekan tombol + untuk mulai mencatat.",color=Muted,fontSize=12.sp)}
 else LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=85.dp)){items(list,key={it.id}){t->
  val positive=t.type=="Pemasukan"
  Card(colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(15.dp)){Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically){
   Box(Modifier.size(40.dp).background(if(positive)Color(0xFFE5F7F0) else Color(0xFFFFECEE),CircleShape),contentAlignment=Alignment.Center){Text(if(positive)"↙" else "↗",color=if(positive)Green else Red,fontSize=22.sp)}
   Spacer(Modifier.width(10.dp));Column(Modifier.weight(1f)){Text(t.title,fontWeight=FontWeight.SemiBold,color=Ink);Text("${t.category} • ${SimpleDateFormat("dd MMM yyyy",Locale("id","ID")).format(Date(t.date))}",fontSize=11.sp,color=Muted)}
   Column(horizontalAlignment=Alignment.End){Text("${if(positive)"+" else "-"}${rp(t.amount)}",fontWeight=FontWeight.Bold,fontSize=13.sp,color=if(positive)Green else Red);IconButton(onClick={delete(t)},modifier=Modifier.size(24.dp)){Icon(Icons.Default.Delete,null,tint=Muted,modifier=Modifier.size(16.dp))}}
  }}
 }}
}
@Composable fun AddDialog(close:()->Unit,save:(Tx)->Unit){
 var type by remember{mutableStateOf("Pengeluaran")};var title by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var cat by remember{mutableStateOf("Makanan")};var menu by remember{mutableStateOf(false)};var error by remember{mutableStateOf(false)}
 val cats=if(type=="Pemasukan")listOf("Gaji","Bonus","Usaha","Investasi","Hadiah","Lainnya") else listOf("Masak","Makanan","Transportasi","Belanja","Tagihan","Kesehatan","Hiburan","Pendidikan","Lainnya")
 AlertDialog(onDismissRequest=close,title={Text("Tambah transaksi",fontWeight=FontWeight.Bold)},text={Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
  Row{FilterChip(type=="Pengeluaran",{type="Pengeluaran";cat="Makanan"},{Text("Pengeluaran")});Spacer(Modifier.width(6.dp));FilterChip(type=="Pemasukan",{type="Pemasukan";cat="Gaji"},{Text("Pemasukan")})}
  OutlinedTextField(title,{title=it},label={Text("Keterangan")},singleLine=true)
  OutlinedTextField(amount,{amount=it.filter(Char::isDigit)},label={Text("Jumlah (Rp)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),singleLine=true)
  Box{OutlinedButton(onClick={menu=true},modifier=Modifier.fillMaxWidth()){Text("Kategori: $cat")};DropdownMenu(menu,{menu=false}){cats.forEach{DropdownMenuItem(text={Text(it)},onClick={cat=it;menu=false})}}}
  if(error)Text("Isi keterangan dan jumlah yang valid.",color=Red,fontSize=12.sp)
 }},confirmButton={TextButton(onClick={val n=amount.toLongOrNull();if(title.isNotBlank()&&n!=null&&n>0){val now=System.currentTimeMillis();save(Tx(now,title.trim(),n,type,cat,now))}else error=true}){Text("Simpan")}},dismissButton={TextButton(onClick=close){Text("Batal")}})
}
fun rp(n:Long)=NumberFormat.getCurrencyInstance(Locale("id","ID")).apply{maximumFractionDigits=0;minimumFractionDigits=0}.format(n)
fun monthName(m:Int)=listOf("Januari","Februari","Maret","April","Mei","Juni","Juli","Agustus","September","Oktober","November","Desember")[m.coerceIn(0,11)]


@Composable fun BudgetScreen(data:List<Tx>,cookBudget:Long,freeBudget:Long,savings:Long,pin:String,
 setCook:(Long)->Unit,setFree:(Long)->Unit,setSavings:(Long)->Unit,setPin:(String)->Unit){
 val cooking=data.filter{it.type=="Pengeluaran"&&it.category=="Masak"&&sameMonth(it.date)}.sumOf{it.amount}
 val free=data.filter{it.type=="Pengeluaran"&&it.category!="Masak"&&sameMonth(it.date)}.sumOf{it.amount}
 var edit by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var showPin by remember{mutableStateOf(false)};var enteredPin by remember{mutableStateOf("")};var action by remember{mutableStateOf("deposit")};var showPinSetup by remember{mutableStateOf(false)};var newPin by remember{mutableStateOf("")};var error by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
  Text("Anggaran & Tabungan",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Ink)
  Text("Pantau batas pengeluaran dan amankan uang simpanan.",fontSize=12.sp,color=Muted)
  Spacer(Modifier.height(12.dp))
  Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Navy),shape=RoundedCornerShape(22.dp)){
   Column(Modifier.padding(18.dp)){
    Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.Lock,null,tint=Color.White);Spacer(Modifier.width(8.dp));Text("TABUNGAN TERKUNCI",color=Color.LightGray,fontSize=12.sp,fontWeight=FontWeight.Bold)}
    Text(rp(savings),fontSize=27.sp,fontWeight=FontWeight.Bold,color=Color.White)
    Text(if(pin.isBlank())"Buat PIN untuk mengunci tabungan." else "Tabungan tersimpan aman di perangkat ini.",fontSize=11.sp,color=Color.LightGray)
    Spacer(Modifier.height(12.dp));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     Button(onClick={action="deposit";amount="";showPin=true},colors=ButtonDefaults.buttonColors(containerColor=Green)){Text("+ Tambah")}
     OutlinedButton(onClick={action="withdraw";amount="";showPin=true},colors=ButtonDefaults.outlinedButtonColors(contentColor=Color.White)){Text("Ambil")}
     TextButton(onClick={showPinSetup=true}){Text(if(pin.isBlank())"Buat PIN" else "Ubah PIN",color=Color.White)}
    }
   }
  }
  Spacer(Modifier.height(14.dp));Text("BUDGET BULAN INI",fontWeight=FontWeight.Bold,color=Ink,fontSize=13.sp)
  BudgetCard("🍳 Budget Masak",cooking,cookBudget,Blue,{edit="cook";amount=cookBudget.toString()})
  BudgetCard("🎉 Budget Bebas",free,freeBudget,Green,{edit="free";amount=freeBudget.toString()})
  Text("Pengeluaran kategori Masak dihitung dari transaksi berkategori Masak. Kategori lain masuk Budget Bebas.",fontSize=11.sp,color=Muted)
 }
 if(edit.isNotBlank()) AlertDialog(onDismissRequest={edit=""},title={Text("Atur ${if(edit=="cook")"Budget Masak" else "Budget Bebas"}")},text={OutlinedTextField(amount,{amount=it.filter(Char::isDigit)},label={Text("Batas anggaran (Rp)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number))},confirmButton={TextButton(onClick={val n=amount.toLongOrNull();if(n!=null&&n>0){if(edit=="cook")setCook(n) else setFree(n);edit=""}}){Text("Simpan")}},dismissButton={TextButton(onClick={edit=""}){Text("Batal")}})
 if(showPin) AlertDialog(onDismissRequest={showPin=false;enteredPin=""},title={Text("Verifikasi PIN")},text={Column{OutlinedTextField(enteredPin,{enteredPin=it.filter(Char::isDigit).take(6)},label={Text("PIN tabungan")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword));OutlinedTextField(amount,{amount=it.filter(Char::isDigit)},label={Text("Nominal (Rp)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number));if(error)Text("PIN salah atau nominal tidak valid.",color=Red)}},confirmButton={TextButton(onClick={val n=amount.toLongOrNull();if(pin.isNotBlank()&&enteredPin==pin&&n!=null&&n>0&&(action=="deposit"||n<=savings)){setSavings(if(action=="deposit")savings+n else savings-n);showPin=false;enteredPin="";error=false}else error=true}){Text("Konfirmasi")}},dismissButton={TextButton(onClick={showPin=false;error=false}){Text("Batal")}})
 if(showPinSetup) AlertDialog(onDismissRequest={showPinSetup=false},title={Text("Atur PIN Tabungan")},text={Column{OutlinedTextField(newPin,{newPin=it.filter(Char::isDigit).take(6)},label={Text("PIN baru (4–6 angka)")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.NumberPassword));if(error)Text("Masukkan PIN 4–6 angka.",color=Red)}},confirmButton={TextButton(onClick={if(newPin.length in 4..6){setPin(newPin);newPin="";showPinSetup=false;error=false}else error=true}){Text("Simpan PIN")}},dismissButton={TextButton(onClick={showPinSetup=false;error=false}){Text("Batal")}})
}
@Composable fun BudgetCard(title:String,used:Long,limit:Long,color:Color,onEdit:()->Unit){
 val ratio=if(limit<=0)0f else (used.toFloat()/limit).coerceIn(0f,1f)
 Card(Modifier.fillMaxWidth().padding(vertical=5.dp),colors=CardDefaults.cardColors(containerColor=Color.White),shape=RoundedCornerShape(18.dp)){
  Column(Modifier.padding(14.dp)){
   Row(verticalAlignment=Alignment.CenterVertically){Text(title,fontWeight=FontWeight.Bold,color=Ink,modifier=Modifier.weight(1f));IconButton(onClick=onEdit){Icon(Icons.Default.Edit,null,tint=Blue)}}
   Row(verticalAlignment=Alignment.Bottom){Text(rp(used),fontWeight=FontWeight.Bold,fontSize=18.sp,color=Ink);Text(" / ${rp(limit)}",fontSize=12.sp,color=Muted)}
   Spacer(Modifier.height(8.dp));Box(Modifier.fillMaxWidth().height(10.dp).background(Color(0xFFE9EDF5),CircleShape)){Box(Modifier.fillMaxWidth(ratio).fillMaxHeight().background(if(ratio>=1f)Red else color,CircleShape))}
   Text(if(used>limit)"Melebihi anggaran ${rp(used-limit)}" else "Sisa ${rp(limit-used)}",fontSize=11.sp,color=if(used>limit)Red else Muted)
  }
 }
}
fun sameMonth(time:Long):Boolean{val a=Calendar.getInstance().apply{timeInMillis=time};val b=Calendar.getInstance();return a.get(Calendar.MONTH)==b.get(Calendar.MONTH)&&a.get(Calendar.YEAR)==b.get(Calendar.YEAR)}
