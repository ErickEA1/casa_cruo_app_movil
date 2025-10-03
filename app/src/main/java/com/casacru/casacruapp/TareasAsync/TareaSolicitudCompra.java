package com.casacru.casacruapp.TareasAsync;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Environment;
import android.widget.Toast;

import com.casacru.casacruapp.Conexion.Conexiones;
import com.casacru.casacruapp.Modelo.DtoProductos;
import com.casacru.casacruapp.SQLite.DatabaseHelper;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TareaSolicitudCompra extends AsyncTask<Object,Void,String> {
private Connection con;
private Conexiones conexiones;
private String anio,mes, AlmacenB, IdUnidadBase;
private ArrayList<DtoProductos> Productos;
private String Existencia1,Existencia2,Existencia3,Existencia4,Existencia5;
private String IP61,PUERTO61,BD61,CONTRASENIA61,USUARIO61;
private Context context;

    public TareaSolicitudCompra(Connection con, ArrayList<DtoProductos> p , Context _context) {
        this.con = con;
        Productos = p;
        context=_context;
        Fecha();
        conexiones=new Conexiones();
    }

    @Override
    protected void onPreExecute() {

    }

    @Override
    protected String doInBackground(Object... objects) {
        buscard();
        Workbook workbook = new HSSFWorkbook();
        org.apache.poi.ss.usermodel.Cell celda = null;
        org.apache.poi.ss.usermodel.Cell celda1 = null;
        org.apache.poi.ss.usermodel.Cell celda2 = null;
        org.apache.poi.ss.usermodel.Cell celda3 = null;
        org.apache.poi.ss.usermodel.Cell celda4 = null;

        Sheet sheet = null;
        Sheet sheet1 = null;
        Sheet sheet2 = null;
        Sheet sheet3 = null;
        Sheet sheet4 = null;

        sheet = workbook.createSheet("TODOS-GENERAL");
        sheet1 = workbook.createSheet("PLOMERIA");
        sheet2 = workbook.createSheet("PVC");
        sheet3 = workbook.createSheet("TUBO PLUS");
        sheet4 = workbook.createSheet("LIMPIEZA");

        Row row = null;
        row = sheet.createRow(0);

        Row row1 = null;
        row1 = sheet1.createRow(0);

        Row row2 = null;
        row2 = sheet2.createRow(0);

        Row row3 = null;
        row3 = sheet3.createRow(0);

        Row row4 = null;
        row4 = sheet4.createRow(0);
       // -----------------------------------------------------------------------
        celda3 = row3.createCell(0);
        celda3.setCellValue("CODIGO");

        celda3 = row3.createCell(1);
        celda3.setCellValue("DESCRIPCION");

        celda3 = row3.createCell(2);
        celda3.setCellValue("CANTIDAD SOLICITADA");

        celda3 = row3.createCell(3);
        celda3.setCellValue("UNIDAD DE MEDIDA");

        celda3 = row3.createCell(4);
        celda3.setCellValue("COSTO UNITARIO");

        celda3 = row3.createCell(5);
        celda3.setCellValue("EXISTENCIA TIEND. DENGUI");

        celda3 = row3.createCell(6);
        celda3.setCellValue("EXISTENCIA TIEND. NOPALA");

        celda3 = row3.createCell(7);
        celda3.setCellValue("EXISTENCIA TIEND. 61");

        celda3 = row3.createCell(8);
        celda3.setCellValue("EXISTENCIA TIEND. PUEBLO NUEVO");

        celda3 = row3.createCell(9);
        celda3.setCellValue("EXISTENCIA ALM. DENGUI");

        celda3 = row3.createCell(10);
        celda3.setCellValue("EXISTENCIA TOTAL");

        //--------------------------------------------------------------------------

        celda = row.createCell(0);
        celda.setCellValue("CODIGO");

        celda = row.createCell(1);
        celda.setCellValue("DESCRIPCION");

        celda = row.createCell(2);
        celda.setCellValue("CANTIDAD SOLICITADA");

        celda = row.createCell(3);
        celda.setCellValue("UNIDAD DE MEDIDA");

        celda = row.createCell(4);
        celda.setCellValue("COSTO UNITARIO");

        celda = row.createCell(5);
        celda.setCellValue("EXISTENCIA TIEND. DENGUI");

        celda = row.createCell(6);
        celda.setCellValue("EXISTENCIA TIEND. NOPALA");

        celda = row.createCell(7);
        celda.setCellValue("EXISTENCIA TIEND. 61");

        celda = row.createCell(8);
        celda.setCellValue("EXISTENCIA TIEND. PUEBLO NUEVO");

        celda = row.createCell(9);
        celda.setCellValue("EXISTENCIA ALM. DENGUI");

        celda = row.createCell(10);
        celda.setCellValue("EXISTENCIA TOTAL");
        //------------------------------------------------------------------------
        celda1 = row1.createCell(0);
        celda1.setCellValue("CODIGO");

        celda1 = row1.createCell(1);
        celda1.setCellValue("DESCRIPCION");

        celda1 = row1.createCell(2);
        celda1.setCellValue("CANTIDAD SOLICITADA");

        celda1 = row1.createCell(3);
        celda1.setCellValue("UNIDAD DE MEDIDA");

        celda1 = row1.createCell(4);
        celda1.setCellValue("COSTO UNITARIO");

        celda1 = row1.createCell(5);
        celda1.setCellValue("EXISTENCIA TIEND. DENGUI");

        celda1 = row1.createCell(6);
        celda1.setCellValue("EXISTENCIA TIEND. NOPALA");

        celda1 = row1.createCell(7);
        celda1.setCellValue("EXISTENCIA TIEND. 61");

        celda1 = row1.createCell(8);
        celda1.setCellValue("EXISTENCIA TIEND. PUEBLO NUEVO");

        celda1 = row1.createCell(9);
        celda1.setCellValue("EXISTENCIA ALM. DENGUI");

        celda1 = row1.createCell(10);
        celda1.setCellValue("EXISTENCIA TOTAL");
        //------------------------------------------------------------------------
        celda2 = row2.createCell(0);
        celda2.setCellValue("CODIGO");

        celda2 = row2.createCell(1);
        celda2.setCellValue("DESCRIPCION");

        celda2 = row2.createCell(2);
        celda2.setCellValue("CANTIDAD SOLICITADA");

        celda2 = row2.createCell(3);
        celda2.setCellValue("UNIDAD DE MEDIDA");

        celda2 = row2.createCell(4);
        celda2.setCellValue("COSTO UNITARIO");

        celda2 = row2.createCell(5);
        celda2.setCellValue("EXISTENCIA TIEND. DENGUI");

        celda2 = row2.createCell(6);
        celda2.setCellValue("EXISTENCIA TIEND. NOPALA");

        celda2 = row2.createCell(7);
        celda2.setCellValue("EXISTENCIA TIEND. 61");

        celda2 = row2.createCell(8);
        celda2.setCellValue("EXISTENCIA TIEND. PUEBLO NUEVO");

        celda2 = row2.createCell(9);
        celda2.setCellValue("EXISTENCIA ALM. DENGUI");

        celda2 = row2.createCell(10);
        celda2.setCellValue("EXISTENCIA TOTAL");
        //------------------------------------------------------------------------
        celda4 = row4.createCell(0);
        celda4.setCellValue("CODIGO");

        celda4 = row4.createCell(1);
        celda4.setCellValue("DESCRIPCION");

        celda4 = row4.createCell(2);
        celda4.setCellValue("CANTIDAD SOLICITADA");

        celda4 = row4.createCell(3);
        celda4.setCellValue("UNIDAD DE MEDIDA");

        celda4 = row4.createCell(4);
        celda4.setCellValue("COSTO UNITARIO");

        celda4 = row4.createCell(5);
        celda4.setCellValue("EXISTENCIA TIEND. DENGUI");

        celda4 = row4.createCell(6);
        celda4.setCellValue("EXISTENCIA TIEND. NOPALA");

        celda4 = row4.createCell(7);
        celda4.setCellValue("EXISTENCIA TIEND. 61");

        celda4 = row4.createCell(8);
        celda4.setCellValue("EXISTENCIA TIEND. PUEBLO NUEVO");

        celda4 = row4.createCell(9);
        celda4.setCellValue("EXISTENCIA ALM. DENGUI");

        celda4 = row4.createCell(10);
        celda4.setCellValue("EXISTENCIA TOTAL");
        //------------------------------------------------------------------------
        int l1=1,l2=1,l3 = 1,l4=1,l5=1;
         for(int x=0; x<Productos.size();x++) {
            Existencia1 = "0";
            Existencia2 = "0";
            Existencia3 = "0";
            Existencia4 = "0";
            Existencia5 = "0";
            String IdProducto="";
             String IdProducto61="";
             String Class1="";
            String UltimoCosto="";
            String ExistenciaTotal = "0";


                    IdProducto = consultarIdProducto(Productos.get(x).getCodigoProducto());
                    Class1=ConsultarGrupo();
                    IdProducto61 = consultarIdProducto61(Productos.get(x).getCodigoProducto());

                    if(Class1.equals("AS")){
                        int o = 0;
                        row1 = sheet1.createRow(l1);
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Productos.get(x).getCodigoProducto());
                        o++;

                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Productos.get(x).getNombreProducto());
                        o++;

                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Productos.get(x).getCantidad());
                        o++;

                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Productos.get(x).getUnidad());
                        o++;

                        UltimoCosto=ConsultaCosto(IdProducto);
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(UltimoCosto);

                        Existencia1=existenciaAlmacen8(IdProducto);
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Existencia1);

                        Existencia2=existenciaAlmacen9(IdProducto);
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Existencia2);

                        Existencia5=existenciaAlmacen2(IdProducto61);
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Existencia5);

                        Existencia3=existenciaAlmacen11(IdProducto);
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Existencia3);

                        Existencia4=existenciaAlmacen1(IdProducto);
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(Existencia4);

                        ExistenciaTotal= String.valueOf(Double.parseDouble(Existencia1)+Double.parseDouble(Existencia2)+Double.parseDouble(Existencia3)+Double.parseDouble(Existencia4));
                        o++;
                        celda1 = row1.createCell(o);
                        celda1.setCellValue(ExistenciaTotal);
                        l1++;
                    }

                    if(Class1.equals("AT")){
                        int o = 0;
                        row2 = sheet2.createRow(l2);
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Productos.get(x).getCodigoProducto());
                        o++;

                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Productos.get(x).getNombreProducto());
                        o++;

                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Productos.get(x).getCantidad());
                        o++;

                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Productos.get(x).getUnidad());
                        o++;

                        UltimoCosto=ConsultaCosto(IdProducto);
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(UltimoCosto);

                        Existencia1=existenciaAlmacen8(IdProducto);
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Existencia1);

                        Existencia2=existenciaAlmacen9(IdProducto);
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Existencia2);

                        Existencia5=existenciaAlmacen2(IdProducto61);
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Existencia5);

                        Existencia3=existenciaAlmacen11(IdProducto);
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Existencia3);

                        Existencia4=existenciaAlmacen1(IdProducto);
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(Existencia4);

                        ExistenciaTotal= String.valueOf(Double.parseDouble(Existencia1)+Double.parseDouble(Existencia2)+Double.parseDouble(Existencia3)+Double.parseDouble(Existencia4));
                        o++;
                        celda2 = row2.createCell(o);
                        celda2.setCellValue(ExistenciaTotal);
                        l2++;
                    }

                    if(Class1.equals("AX")){
                        int o = 0;
                        row3 = sheet3.createRow(l3);
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Productos.get(x).getCodigoProducto());
                        o++;

                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Productos.get(x).getNombreProducto());
                        o++;

                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Productos.get(x).getCantidad());
                        o++;

                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Productos.get(x).getUnidad());
                        o++;

                        UltimoCosto=ConsultaCosto(IdProducto);
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(UltimoCosto);

                        Existencia1=existenciaAlmacen8(IdProducto);
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Existencia1);

                        Existencia2=existenciaAlmacen9(IdProducto);
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Existencia2);

                        Existencia5=existenciaAlmacen2(IdProducto61);
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Existencia5);

                        Existencia3=existenciaAlmacen11(IdProducto);
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Existencia3);

                        Existencia4=existenciaAlmacen1(IdProducto);
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(Existencia4);

                        ExistenciaTotal= String.valueOf(Double.parseDouble(Existencia1)+Double.parseDouble(Existencia2)+Double.parseDouble(Existencia3)+Double.parseDouble(Existencia4));
                        o++;
                        celda3 = row3.createCell(o);
                        celda3.setCellValue(ExistenciaTotal);
                        l3++;
                    }

                    if(Class1.equals("AV")){
                        int o = 0;
                        row4 = sheet4.createRow(l4);
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Productos.get(x).getCodigoProducto());
                        o++;

                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Productos.get(x).getNombreProducto());
                        o++;

                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Productos.get(x).getCantidad());
                        o++;

                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Productos.get(x).getUnidad());
                        o++;

                        UltimoCosto=ConsultaCosto(IdProducto);
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(UltimoCosto);

                        Existencia1=existenciaAlmacen8(IdProducto);
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Existencia1);

                        Existencia2=existenciaAlmacen9(IdProducto);
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Existencia2);

                        Existencia5=existenciaAlmacen2(IdProducto61);
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Existencia5);

                        Existencia3=existenciaAlmacen11(IdProducto);
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Existencia3);

                        Existencia4=existenciaAlmacen1(IdProducto);
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(Existencia4);

                        ExistenciaTotal= String.valueOf(Double.parseDouble(Existencia1)+Double.parseDouble(Existencia2)+Double.parseDouble(Existencia3)+Double.parseDouble(Existencia4));
                        o++;
                        celda4 = row4.createCell(o);
                        celda4.setCellValue(ExistenciaTotal);
                        l4++;
                    }

                    if(Class1 != null) {
                        int o = 0;
                        row = sheet.createRow(l5);
                        celda = row.createCell(o);
                        celda.setCellValue(Productos.get(x).getCodigoProducto());
                        o++;

                        celda = row.createCell(o);
                        celda.setCellValue(Productos.get(x).getNombreProducto());
                        o++;

                        celda = row.createCell(o);
                        celda.setCellValue(Productos.get(x).getCantidad());
                        o++;

                        celda = row.createCell(o);
                        celda.setCellValue(Productos.get(x).getUnidad());
                        o++;

                        UltimoCosto = ConsultaCosto(IdProducto);
                        celda = row.createCell(o);
                        celda.setCellValue(UltimoCosto);

                        Existencia1 = existenciaAlmacen8(IdProducto);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(Existencia1);

                        Existencia2 = existenciaAlmacen9(IdProducto);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(Existencia2);

                        Existencia5 = existenciaAlmacen2(IdProducto61);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(Existencia5);

                        Existencia3 = existenciaAlmacen11(IdProducto);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(Existencia3);

                        Existencia4 = existenciaAlmacen1(IdProducto);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(Existencia4);
                        float resSuma=(Float.parseFloat(Existencia1) + Float.parseFloat(Existencia2) + Float.parseFloat(Existencia3) + Float.parseFloat(Existencia4));
                        ExistenciaTotal = String.valueOf(resSuma);
                        o++;
                        celda = row.createCell(o);
                        celda.setCellValue(ExistenciaTotal);
                        l5++;
                    }

                }


        String pdfPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
        File file2 = new File(pdfPath, "Solicitud de compra.xls");
        FileOutputStream outputStream = null;

        try {
            outputStream = new FileOutputStream(file2);
            workbook.write(outputStream);

        } catch (Exception ex) {
String message=ex.getMessage();
        }
        return "";
    }

    @Override
    protected void onPostExecute(String total) {
        Toast.makeText(context, "Documento creado",Toast.LENGTH_SHORT).show();
    }

    /**
     * Consultar el id y nombre del producto escaneado del almacen dengui, tienda dengui, tienda nopala
     */
    public String consultarIdProducto(String CodProd) {
        String  IdProducto=null;
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDPRODUCTO,CIDVALORCLASIFICACION1 FROM admProductos where CCODIGOPRODUCTO='" + CodProd + "'");
            if (rs.next()) {
                IdProducto = rs.getString(1);
                IdUnidadBase=rs.getString(2);
            }
        } catch (Exception e) {
              }
        return IdProducto;
    }
    public String ConsultarGrupo(){
        String Class1="";
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CCODIGOVALORCLASIFICACION FROM admClasificacionesValores WHERE CIDVALORCLASIFICACION='" + IdUnidadBase + "' and CIDCLASIFICACION='" + 25 + "'");
            if(rs.next()){
               Class1=rs.getString(1);
            }

        }catch (SQLException e){
            String Mensaje=e.getMessage();
        }
return Class1;
    }

    /**
     * Consultar el id y nombre del producto escaneado del almacen dengui, tienda dengui, tienda nopala
     */
    public String consultarIdProducto61(String CodProd) {
        String  IdProducto=null;
        try {
            Statement stm = conexiones.conexion(IP61,PUERTO61,BD61,USUARIO61,CONTRASENIA61).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDPRODUCTO FROM admProductos where CCODIGOPRODUCTO='" + CodProd + "'");
            if (rs.next()) {
                IdProducto = rs.getString(1);
            }
        } catch (Exception e) {
            String Message=e.getMessage();
        }
        return IdProducto;
    }

    public String ConsultaCosto(String IdProducto) {
        String UltimoCosto="0";
        try {
            AlmacenB="1";
            Statement stm4 = con.createStatement();
            String consultaCC = "SELECT TOP 1 CULTIMOCOSTOH FROM admCostosHistoricos WHERE CIDPRODUCTO='" + IdProducto + "' and CIDALMACEN='" + AlmacenB + "' ORDER BY CIDCOSTOH DESC";
            ResultSet rsCC = stm4.executeQuery(consultaCC);
            if (rsCC.next()) {
                UltimoCosto = rsCC.getString(1);
            }
            stm4.close();
        } catch (SQLException e) {

               }
        return UltimoCosto;
    }


    /**
     *Busca los parametros de conexion el la base de datos SQLite del aplicativo
     */
    public void buscard() {
        try {
            DatabaseHelper dbh = new DatabaseHelper(context, "Conexion", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();

            Cursor fila = database.rawQuery
                    ("select ip, puerto, contraseña, bd, idAlmacen,usuario from parametros where Id=2", null);

            if (fila.moveToFirst()) {
                IP61=(fila.getString(0));
                PUERTO61=(fila.getString(1));
                USUARIO61=(fila.getString(5));
                CONTRASENIA61=(fila.getString(2));
                BD61=(fila.getString(3));
                database.close();
            } else {

            }
        }catch (Exception ex){

        }
    }

    /**
     * Calcula la existencia del producto en el almacen dengui dependiendo
     * de los valores consultados en la base de datos
     */
    public String existenciaAlmacen1(String IdProducto){
        String ExistenciaT1="";
        try {
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='1'");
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
            String Existencia="0";
            Existencia=String.valueOf(total);
            ExistenciaT1=Existencia;

        }catch(Exception ex){

        }
        return ExistenciaT1;
    }

    /**
     * Calcula la existencia del producto en el almacen dengui dependiendo
     * de los valores consultados en la base de datos
     */
    public String existenciaAlmacen2(String IdProducto){
        String ExistenciaT5="";
        try {
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio61();
            Statement stm = conexiones.conexion(IP61,PUERTO61,BD61,USUARIO61,CONTRASENIA61).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='1'");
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
            String Existencia="0";
            Existencia=String.valueOf(total);
            ExistenciaT5=Existencia;

        }catch(Exception ex){

        }
        return ExistenciaT5;
    }

    /**
     * Calcula la existencia del producto en el Tienda dengui dependiendo
     * de los valores consultados en la base de datos
     */
    public String existenciaAlmacen8(String IdProducto){
        String ExistenciaT2="";
        try {
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio();

            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='11'");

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
            String Existencia="0";
            Existencia=String.valueOf(total);
            ExistenciaT2=Existencia;
        }catch(Exception ex){

        }
        return ExistenciaT2;
    }

    /**
     * Calcula la existencia del producto en tienda nopala dependiendo
     * de los valores consultados en la base de datos
     */
    public String existenciaAlmacen9(String IdProducto){
        String ExistenciaT3="";
        try {
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='12'");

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
            String Existencia="0";
            Existencia=String.valueOf(total);
            ExistenciaT3=Existencia;
        }catch(Exception ex){

        }
        return ExistenciaT3;
    }

    /**
     * Calcula la existencia del producto en tienda puevlo nuevo dependiendo
     * de los valores consultados en la base de datos
     */
    public String existenciaAlmacen11(String IdProducto){
        String ExistenciaT4="";
        try {
            String entradasp="",salidasp="",ejercicio="";
            ejercicio=getEjercicio();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='13'");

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
            String Existencia="0";
            Existencia=String.valueOf(total);
            ExistenciaT4=Existencia;
      }catch(Exception ex){
        }
        return ExistenciaT4;
    }

    /**
     * obtiene los valores de la fecha por separado (dia, mes, año)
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
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDEJERCICIO FROM admEjercicios where CEJERCICIO='" + anio + "'");

            if (rs.next()) {
                ejercicio=rs.getString(1);
            }
            return ejercicio;
        } catch (Exception e) {
            //Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return ejercicio;
    }

    /**
     * Consulta el ejercicio al que corresponde la fecha actual
     * @return
     */
    public String getEjercicio61(){
        String ejercicio="";
        try {
            Statement stm = conexiones.conexion(IP61,PUERTO61,BD61,USUARIO61,CONTRASENIA61).createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDEJERCICIO FROM admEjercicios where CEJERCICIO='" + anio + "'");

            if (rs.next()) {
                ejercicio=rs.getString(1);
            }else{
                Statement stm1 = conexiones.conexion(IP61,PUERTO61,BD61,USUARIO61,CONTRASENIA61).createStatement();
                ResultSet rs1 = stm1.executeQuery("SELECT CIDEJERCICIO FROM admEjercicios where CEJERCICIO='" + anio + "'");
                if (rs1.next()) {
                    ejercicio = rs1.getString(1);
                }
            }
            return ejercicio;
        } catch (Exception e) {
                  }
        return ejercicio;
    }




}
