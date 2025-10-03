package com.casacru.casacruapp.Almacen;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.casacru.casacruapp.Compras.SolicitudDeCompra;
import com.casacru.casacruapp.Conexion.Conexiones;
import com.casacru.casacruapp.Dialog.DialogError;
import com.casacru.casacruapp.Dialog.DialogErrorProducto;
import com.casacru.casacruapp.Dialog.DialogLogin;
import com.casacru.casacruapp.General.Home;
import com.casacru.casacruapp.General.ListadoProductos;
import com.casacru.casacruapp.General.ListadoProductos2;
import com.casacru.casacruapp.Modelo.ModeloProductos;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseHelper;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;


public class Inventarios extends AppCompatActivity {
    private String IDUnidadM, UnidadM, almacen,folio,UltimoCosto,ExistenciaActual,Grupo,IdGrupo,user;
    private TextView txtcodpro,CnomProd,txtExistenciaActua;
    private EditText txtExistenciaContada;
    private Button btnescan,btnbuscar,buttonGuardar;
    private Context context;
    private String IP, PUERTO, USUARIO, CONTRASEÑA, BD, idAlma, AlmacenB;
    private String mes,anio,IdProducto,AlmacenInventario;
    private String txtAlm1, txtAlm8, txtAlm2;
    private Boolean AcsAlmacen, AcsCompras, AcsVentas;
    private Conexiones con;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventarios);
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            context = this;
            con=new Conexiones();
            ObtenerSharePreferences();
            Fecha();
            CnomProd = (TextView) findViewById(R.id.textNomPro);
            txtcodpro = (TextView) findViewById(R.id.txtCod);
            txtExistenciaActua = (TextView) findViewById(R.id.txtExistenciaActual);
            txtExistenciaContada = (EditText) findViewById(R.id.txtExistenciaContada);
            btnescan = (Button) findViewById(R.id.btnEscanear);
            btnescan.setOnClickListener(nOnClickListener);
            btnbuscar = (Button) findViewById(R.id.btnBusca2);
            btnbuscar.setOnClickListener(nOnClickListener);
            buttonGuardar = (Button) findViewById(R.id.buttonGuardar);
            ObtenerSharePreferences1();
            Recuperar();


            Toast.makeText(context, almacen+", "+folio, Toast.LENGTH_SHORT).show();
        }catch (Exception ex){

        }

    }

    /**
     * Este metodo se encarga de llenar la barra de menu
     * @param menu plantilla del contenido de la barra de menu (xml)
     * @return
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);

        return super.onCreateOptionsMenu(menu);
    }

    /**
     * En este metodo se asignan las acciones que se realizaran cuando se de clic
     * en alguna opcion dentro de la barra de menu
     * @param item
     * @return
     */
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()){
            case android.R.id.home:
                finish();
                break;

        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Este metodo se escarga de las acciones onClick de cada boton existente dentro la la actividad
     */
    private View.OnClickListener nOnClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {

            switch (v.getId()) {
                case R.id.btnEscanear:
                    new IntentIntegrator(Inventarios.this).initiateScan();
                    Limpiar();
                    if(almacen.equals("TIENDA DENGUI")){
                        buscard("1");
                        AlmacenInventario="8";
                        idAlma="8";
                    }else if(almacen.equals("TIENDA NOPALA")){
                        buscard("1");
                        idAlma="9";
                        AlmacenInventario="9";
                    }else if(almacen.equals("TIENDA PUEBLO NUEVO")){
                        buscard("1");
                        idAlma="11";
                        AlmacenInventario="11";
                    }else if(almacen.equals("ALMACEN DENGUI")){
                        buscard("1");
                        idAlma="1";
                        AlmacenInventario="1";
                    }else if(almacen.equals("TIENDA 61")){
                        buscard("2");
                       // idAlma="14";
                        idAlma="4";
                        AlmacenInventario="2";
                    }else if(almacen.equals("LAGUNAS OAXACA")){
                        buscard("3");
                        idAlma="3";
                        AlmacenInventario="3";
                    }else if(almacen.equals("SANTO DOMINGO")){
                        buscard("4");
                        BD="adSANTODOMINGO";
                        AlmacenInventario="5";
                    }else if(almacen.equals("MATIAS ROMERO")){
                        buscard("3");
                        idAlma="4";
                        AlmacenInventario="4";
                    }
                    break;
                case R.id.btnBusca2:
                    try{
                        btnbuscar.setEnabled(false);
                        if(AlmacenInventario=="2"){
                            Intent intent=new Intent(context, ListadoProductos2.class);
                            intent.putExtra("Param","4");
                            intent.putExtra("Almacen","2");
                            startActivity(intent);
                            finish();
                        }else if(AlmacenInventario=="3"){
                            Intent intent=new Intent(context, ListadoProductos2.class);
                            intent.putExtra("Param","4");
                            intent.putExtra("Almacen","3");
                            startActivity(intent);
                            finish();
                        }
                        else if(AlmacenInventario=="4") {
                            Intent intent = new Intent(context, ListadoProductos2.class);
                            intent.putExtra("Param", "4");
                            intent.putExtra("Almacen", "4");
                            startActivity(intent);
                            finish();
                        }else if(AlmacenInventario=="5") {
                            Intent intent = new Intent(context, ListadoProductos2.class);
                            intent.putExtra("Param", "4");
                            intent.putExtra("Almacen", "5");
                            startActivity(intent);
                            finish();
                        } else{
                            Intent intent = new Intent(context, ListadoProductos.class);
                            intent.putExtra("Param", "4");
                            startActivity(intent);
                            finish();
                        }
                    }catch (Exception e){
                        Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    break;
            }
        }
    };

    public void buttonGuardatAction(View v){
        try {
            if (txtExistenciaContada.getText().toString().isEmpty() || txtExistenciaActua.getText().toString().isEmpty()
            || CnomProd.getText().toString().isEmpty() || IdProducto==null || UnidadM==null) {
                txtExistenciaContada.setError("Ningun campo debe estar vacio");
            }else{
                Statement stm = con.conexionInventarios(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
                String consulta = "SELECT NOMBRE_PRODUCTO FROM tbl_Inventario WHERE CODIGO='" + txtcodpro.getText().toString() + "' and ID_ALMACEN='" + AlmacenInventario + "'";
                ResultSet rs = stm.executeQuery(consulta);
                if (rs.next()) {
                    actualizarbd();

                } else {
                    insert();
                }
                Limpiar();
                stm.close();
            }

        }catch (Exception ex){
String mesage= ex.getMessage();
        }
    }

    /**
     * Este metodo permite lanzar el escaner para los codigos de barras.
     * @param requestCode1
     * @param resultCode1
     * @param data1
     */
    protected void onActivityResult(int requestCode1, int resultCode1, @Nullable Intent data1) {
        super.onActivityResult(requestCode1, resultCode1, data1);
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode1, resultCode1, data1);
        if (result != null)
            if (result.getContents() != null) {
                txtcodpro.setText("" + result.getContents());
                try{
                    ConsultaIdAlmacen();
                    IdProducto=null;
                    consultarIdProducto();
                    if(IdProducto!=null){
                        consultarUnidadMedida();
                        existenciaAlmacen1();
                        existenciContada();
                        ConsultarGrupo();
                    }


                }catch (Exception e){
                    Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
    }

    public void Operaciones(){
        try {
            DatabaseOpenHelper dbh = new DatabaseOpenHelper(context, "USUARIOS", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();
            Cursor fila = database.rawQuery("select permiso_Almacen, permiso_Compras,permiso_Ventas from usuario where username='" + user + "'", null);
            verificarAcciones(fila);

        }catch (Exception e){
            String mensaje =e.getMessage();
        }

    }

    public void verificarAcciones(Cursor fila){

        if (fila.moveToNext()) {
            for(int i=0;i<=2;i++){
                if(fila.getInt(i)==1) {
                    if (i == 0) {
                       AcsAlmacen=true;
                    }
                    if (i == 1) {
                        AcsCompras=true;
                    }
                    if (i == 2) {
                       AcsVentas=true;
                    }
                }else {
                    if (i == 0) {
                        AcsAlmacen=false;
                    }
                    if (i == 1) {
                        AcsCompras=false;
                    }
                    if (i == 2) {
                        AcsVentas=false;
                    }
                }
            }
        }
    }

    /**
     * Este metodo realiza la consulta de la existencia de un producto que ya haya sido registrado previamente
     * en caso de no tener un producto registrado con el mismo codigo no traera nada.
     */
    public void existenciContada() {
        try {
            Statement stm = con.conexionInventarios(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            String consulta="SELECT EXISTENCIA_CONTADO FROM tbl_Inventario WHERE CODIGO='" + txtcodpro.getText().toString()+"' and ID_ALMACEN='"+AlmacenInventario+"'";
            ResultSet rs = stm.executeQuery(consulta);
            if (rs.next()) {
                txtExistenciaContada.setText(String.valueOf(rs.getString(1)));
            }
            stm.close();
        }catch (Exception ex){
        String Mensaje=ex.getMessage();
        Toast.makeText(context, Mensaje,Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Este metodo se encarga de realizar una actualizacion de la cantidad contada del producto escaneado
     * o buscado en caso de ya estar registrado en la base de datos de inventario
     */
    public void actualizarbd() {
        try{
            Date date=new Date();
            DateFormat format=new SimpleDateFormat("MM/dd/yy HH:mm:ss");
            String fecha=format.format(date);
            String qry="UPDATE tbl_Inventario SET FECHA='"+fecha+"', COSTO='"+UltimoCosto+"',USUARIO='"+user+"', EXISTENCIA_CONTADO='"+txtExistenciaContada.getText().toString()+"', EXISTENCIA_ACTUAL='"+ExistenciaActual+"'"+
                    " WHERE CODIGO='"+txtcodpro.getText().toString()+"' and ID_ALMACEN='"+AlmacenInventario+"'";

            PreparedStatement rs = con.conexionInventarios(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).prepareStatement(qry);
            rs.executeUpdate();
            rs.close();
            Toast.makeText(context, "¡Listo!", Toast.LENGTH_SHORT).show();
        }catch(SQLException e){
            Toast.makeText(context, "¡Ups! Revisa que no exista una (') o algun campo vacio", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Este metodo realiza la insercion de productos contabilizados o inventariados.
     */
    public void insert() {
        try{
           Date date=new Date();
            DateFormat format=new SimpleDateFormat("MM/dd/yy HH:mm:ss");
            String fecha=format.format(date);
           String tbl="tbl_Inventario";
           String qry="INSERT INTO "+tbl+" (CODIGO, NOMBRE_PRODUCTO, EXISTENCIA_ACTUAL, EXISTENCIA_CONTADO,COSTO, UNIDAD_MEDIDA,GRUPO,ID_ALMACEN,USUARIO,FECHA) " +
                   "VALUES('" + txtcodpro.getText().toString() + "','" + CnomProd.getText().toString() +
                   "','" + ExistenciaActual + "','" + txtExistenciaContada.getText().toString() +
                   "','" + UltimoCosto + "','"+ UnidadM + "','" + Grupo +"','"+ AlmacenInventario + "','"+ user + "','"+ fecha + "')";
            PreparedStatement rs = con.conexionInventarios(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).prepareStatement(qry);
            rs.executeUpdate();
            rs.close();
            Toast.makeText(context, "¡Listo!", Toast.LENGTH_SHORT).show();
        }catch(SQLException e){
            Toast.makeText(context, "¡Ups! Revisa que no exista una (') o algun campo vacio: error "+e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void ConsultarGrupo(){
        try {
            Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CCODIGOVALORCLASIFICACION FROM admClasificacionesValores WHERE CIDVALORCLASIFICACION='" + IdGrupo + "' and CIDCLASIFICACION='" + 25 + "'");
            if(rs.next()){
                Grupo=rs.getString(1);
            }

        }catch (SQLException e){
            String Mensaje=e.getMessage();
        }

    }

    private void ObtenerSharePreferences1(){
        SharedPreferences sharedPreferences = this.getSharedPreferences("SESIONADMIN",this.MODE_PRIVATE);
        user=sharedPreferences.getString("username","null");
        Operaciones();
    }

    /**
     * Esyte metodo limpia los cuadros de texto de la actividad
     */
    public void Limpiar(){
        txtcodpro.setText("");
        CnomProd.setText("");
        txtExistenciaActua.setText("");
        txtExistenciaContada.setText("");
        ExistenciaActual=null;
        UnidadM=null;
        UltimoCosto="0";
        Grupo=null;

    }

    /**
     * Este metodo se encarga  de realizar cambios en el id del almacen  dependiendo del nombre de
     * almacen seleccionado
     */
    public void Recuperar(){
        try {
            if(almacen.equals("TIENDA DENGUI")){
                buscard("1");
                idAlma="8";
                AlmacenInventario="8";
            }else if(almacen.equals("TIENDA NOPALA")){
                buscard("1");
                idAlma="9";
                AlmacenInventario="9";
            }else if(almacen.equals("ALMACEN DENGUI")){
                buscard("1");
                idAlma="1";
                AlmacenInventario="1";
            }else if(almacen.equals("TIENDA PUEBLO NUEVO")){
                buscard("1");
                idAlma="11";
                AlmacenInventario="11";
            }else if(almacen.equals("TIENDA 61")){
                buscard("2");
                idAlma="4";
                AlmacenInventario="2";
            }else if(almacen.equals("LAGUNAS OAXACA")){
                buscard("3");
                idAlma="3";
                AlmacenInventario="3";
            }else if(almacen.equals("SANTO DOMINGO")){
                buscard("4");
                idAlma="3";
                AlmacenInventario="5";
            }else if(almacen.equals("MATIAS ROMERO")){
                buscard("3");
                idAlma="4";
                AlmacenInventario="4";
            }
            Limpiar();
            ConsultaIdAlmacen();
            ModeloProductos model = (ModeloProductos) getIntent().getSerializableExtra("Elemento");
            txtcodpro.setText(model.getCodProducto());
            if(txtcodpro.getText().toString() != ""){
                IdProducto=null;
                consultarIdProducto();
                if(IdProducto!=null) {
                    consultarUnidadMedida();
                    existenciaAlmacen1();
                    existenciContada();
                    ConsultarGrupo();
                }
            }

        }catch (Exception ex){
            String mensaje=ex.getMessage();
        }
    }

    /**
     * Este metodo obtiene el folio y nombre del almacen seleccionado al inicio de la actividad
     */
    public void ObtenerSharePreferences(){
        SharedPreferences sharedPreferences = this.getSharedPreferences("Datos",this.MODE_PRIVATE);
         almacen=sharedPreferences.getString("Almacen","null");
         folio=sharedPreferences.getString("Folio","null");
    }

    /**
     * Consultar el id y nombre del producto escaneado del almacen dengui, tienda dengui, tienda nopala
     */
    public void consultarIdProducto(){
        try {
            Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDPRODUCTO, CNOMBREPRODUCTO,CIDUNIDADBASE,CIDVALORCLASIFICACION1 FROM admProductos where CCODIGOPRODUCTO='" + txtcodpro.getText().toString() + "'");
            if (rs.next()) {
                IdProducto = rs.getString(1);
                CnomProd.setText(rs.getString(2));
                IDUnidadM= rs.getString(3);
                IdGrupo=rs.getString(4);
            }else{
                new DialogErrorProducto(context);
            }

            Statement stm4 = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            String consultaCC = "SELECT TOP 1 CULTIMOCOSTOH FROM admCostosHistoricos WHERE CIDPRODUCTO='" + IdProducto + "' and CIDALMACEN='"+AlmacenB+"' ORDER BY CIDCOSTOH DESC";
            ResultSet rsCC = stm4.executeQuery(consultaCC);

            if (rsCC.next()) {
                UltimoCosto = rsCC.getString(1);
            }
        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(), "No existe", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Este metodo realiza una consulta al servidor para obtener la unidad de medida del producto.
     */
    public void consultarUnidadMedida(){
        try {
            Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CABREVIATURA FROM admUnidadesMedidaPeso where CIDUNIDAD='" + IDUnidadM + "'");

            if (rs.next()) {
                UnidadM=rs.getString(1);
            }
        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(), "No existe", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     *Busca los parametros dee conexion el la base de datos SQLite del aplicativo
     */
    public void buscard(String id) {
        try {
            DatabaseHelper dbh = new DatabaseHelper(this, "Conexion", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();

            Cursor fila = database.rawQuery
                    ("select ip, puerto, contraseña, bd, idAlmacen,usuario from parametros where Id='"+id+"'", null);

            if (fila.moveToFirst()) {
                IP=(fila.getString(0));
                PUERTO=(fila.getString(1));
                USUARIO=(fila.getString(5));
                CONTRASEÑA=(fila.getString(2));
                BD=(fila.getString(3));
                idAlma=(fila.getString(4));
                database.close();
            } else {
                Toast.makeText(this, "No existen parametros", Toast.LENGTH_SHORT).show();
            }
        }catch (Exception ex){
            Toast.makeText(this, "No existen parametros", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     *  Este metodo realiza una consulta para saber el id del alamcen seleccionado
     */
    public void ConsultaIdAlmacen() {
    try {
        Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
        ResultSet rs = stm.executeQuery("SELECT CIDALMACEN FROM admAlmacenes WHERE CCODIGOALMACEN='"+idAlma+"'");
        if (rs.next()) {
            AlmacenB=rs.getString(1);
        }
    //    Toast.makeText(context, AlmacenB, Toast.LENGTH_SHORT).show();

    }catch(Exception ex){
       // Toast.makeText(context, ex.getMessage(), Toast.LENGTH_SHORT).show();

    }
}

    /**
     * Este metodo realiza una consulta de la existencia actual del producto directamente al servidor
     */
    public void existenciaAlmacen1(){
        try {
            ConsultaIdAlmacen();
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio();
            Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='"+AlmacenB+"'");
            if (rs.next()){
                entradasp=rs.getString(1);
                salidasp=rs.getString(2);
            }else{
                entradasp="0.0";
                salidasp="0.0";
            }
            float entradas=Float.parseFloat(entradasp);
            float salidas=Float.parseFloat(salidasp);
            float total= (entradas)-(salidas);
            String Existencia=String.valueOf(total);
            if(AcsAlmacen && AcsVentas && AcsCompras){
                txtExistenciaActua.setText(Existencia+" "+UnidadM);
            }
            ExistenciaActual=Existencia;
            existenciContada();

        }catch(Exception ex){

            txtExistenciaActua.setText("No existe");
        }
    }

    /**
     * Este metodo obtiene la fecha actual para realizar las consultas de existencias
     */
    public void Fecha() {
        try {
            SimpleDateFormat dtf=new SimpleDateFormat("yyyy/MM/dd");
            Calendar calendar=Calendar.getInstance();
            Date date=calendar.getTime();
            String fetch=dtf.format(date);


            Date dte=new SimpleDateFormat("yyyy/MM/dd").parse(fetch);


            calendar.setTime(dte);

            anio = String.valueOf(calendar.get(Calendar.YEAR));
            int month = (calendar.get(Calendar.MONTH))+1;
            mes=String.valueOf(month);

        }catch (Exception ex){

        }
    }

    /**
     * Consulta el ejercicio al que corresponde la fecha actual
     * @return
     */
    public String getEjercicio(){
        String ejercicio="";
        try {
            Statement stm = con.conexion(this.IP,this.PUERTO,this.BD,this.USUARIO,this.CONTRASEÑA).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDEJERCICIO FROM admEjercicios where CEJERCICIO='" + anio + "'");

            if (rs.next()) {
                ejercicio=rs.getString(1);
            }
            return ejercicio;
        } catch (SQLException e) {
        //    Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return ejercicio;
    }
}