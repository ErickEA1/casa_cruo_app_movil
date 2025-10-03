package com.casacru.casacruapp.TareasAsync;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.widget.Toast;

import com.casacru.casacruapp.Conexion.Conexiones;
import com.casacru.casacruapp.Modelo.DtoProductos;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseHelper;
import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;

import org.apache.poi.ss.usermodel.Workbook;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TareaDocumentoPDF extends AsyncTask<Object,Void, Boolean> {
    private Connection con;
    private Conexiones conexiones;
    private String anio,mes, AlmacenB, IdUnidadBase;
    private ArrayList<DtoProductos> Productos;
    private String Existencia1,Existencia2,Existencia3,Existencia4,Existencia5;
    private String IP61,PUERTO61,BD61,CONTRASENIA61,USUARIO61;
    private Context context;

    public TareaDocumentoPDF(Connection con, ArrayList<DtoProductos> productos, Context context) {
        this.con = con;
        Productos = productos;
        this.context = context;
        Fecha();
    }

    @Override
    protected void onPreExecute() {

    }

    @Override
    protected Boolean doInBackground(Object... objects) {
        try {
            String fecha = Fech();
            String pdfPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
            File archivo = new File(pdfPath, "Solicitud compra -" + fecha + ".pdf");
            OutputStream outputStream = new FileOutputStream(archivo);

            PdfWriter pdfWriter = new PdfWriter(String.valueOf(archivo));
            PdfDocument pdfDocument = new PdfDocument(pdfWriter);
            Document document = new Document(pdfDocument);

            float[] width = {50f, 100f, 50f, 50f, 50f,50f,50f,50f};
            Table table = new Table(width);
            table.setHorizontalAlignment(HorizontalAlignment.CENTER);

            Drawable d1 = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                d1 = context.getDrawable(R.drawable.tu_logo_aqui);
            }
            Bitmap bitmap = ((BitmapDrawable) d1).getBitmap();
            ByteArrayOutputStream stream1 = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream1);
            byte[] bitmapStream = stream1.toByteArray();

            ImageData imageData = ImageDataFactory.create(bitmapStream);
            Image image1 = new Image(imageData);
            image1.setWidth(100f);

            table.addCell(new Cell().add(image1).setBorder(Border.NO_BORDER));
            table.addCell(new Cell(1, 4).add(new Paragraph("Reporte de compras ").setTextAlignment(TextAlignment.CENTER)).setBorder(Border.NO_BORDER));
            table.addCell(new Cell(1,3).add(new Paragraph("Fecha: \n" + fecha)).setBorder(Border.NO_BORDER));

            table.addCell(new Cell().add(new Paragraph("\n")).setBorder(Border.NO_BORDER));
            table.addCell(new Cell().add(new Paragraph("\n")).setBorder(Border.NO_BORDER));
            table.addCell(new Cell().add(new Paragraph("\n")).setBorder(Border.NO_BORDER));
            table.addCell(new Cell(1,5).setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("TIENDA").setTextAlignment(TextAlignment.CENTER)));


            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("CODIGO").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("DESCRIPCION").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("CANTIDAD SOLICITADA").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("DENGUI").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("NOPALA").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("El 61").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("PUEBLO NUEVO").setTextAlignment(TextAlignment.CENTER)));
            table.addCell(new Cell().setFontColor(ColorConstants.WHITE).setBackgroundColor(new DeviceRgb(46, 134, 193)).add(new Paragraph("ALM.DENGUI").setTextAlignment(TextAlignment.CENTER)));

            try {
     //          Toast.makeText(context, "Cargando...", Toast.LENGTH_SHORT).show();
                for(int i=0;i<Productos.size();i++){
                    Existencia1 = "0";
                    Existencia2 = "0";
                    Existencia3 = "0";
                    Existencia4 = "0";
                    Existencia5 = "0";
                    String IdProducto="";
                    String IdProducto61="";
                    String ExistenciaTotal = "0";
                    IdProducto=consultarIdProducto(Productos.get(i).getCodigoProducto());
                    if(IdProducto==null || IdProducto ==""){
                        Existencia1="0";
                        Existencia2="0";
                        Existencia3="0";
                        Existencia4="0";
                        Existencia5="0";
                    }else{
                        Existencia1 = existenciaAlmacen8(IdProducto);
                        Existencia2 = existenciaAlmacen9(IdProducto);
                        Existencia3 = existenciaAlmacen11(IdProducto);
                        Existencia4 = existenciaAlmacen1(IdProducto);
                        Existencia5 = existenciaAlmacen2(IdProducto);

                    }
                    table.addCell(new Cell().add(new Paragraph(Productos.get(i).getCodigoProducto())));
                    table.addCell(new Cell().add(new Paragraph(Productos.get(i).getNombreProducto())));
                    table.addCell(new Cell().add(new Paragraph(Productos.get(i).getCantidad()+" "+Productos.get(i).getUnidad()).setTextAlignment(TextAlignment.CENTER)));
                    table.addCell(new Cell().add(new Paragraph(Existencia1).setTextAlignment(TextAlignment.CENTER)));
                    table.addCell(new Cell().add(new Paragraph(Existencia2).setTextAlignment(TextAlignment.CENTER)));
                    table.addCell(new Cell().add(new Paragraph(Existencia5).setTextAlignment(TextAlignment.CENTER)));
                    table.addCell(new Cell().add(new Paragraph(Existencia3).setTextAlignment(TextAlignment.CENTER)));
                    table.addCell(new Cell().add(new Paragraph(Existencia4).setTextAlignment(TextAlignment.CENTER)));
                   }
                document.add(table);
                document.close();
       //         Toast.makeText(context, "Documento creado", Toast.LENGTH_SHORT).show();
                //Toast.makeText(context, NomAlmacen, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
String mensaje=e.getMessage();
            }
        } catch (Exception e) {

        }
        return true;
    }

    @Override
    protected void onPostExecute(Boolean aBoolean) {
        super.onPostExecute(aBoolean);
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
            ejercicio=getEjercicio();
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CENTRADASPERIODO"+mes+", CSALIDASPERIODO"+mes+" from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='"+ejercicio+"' and CIDPRODUCTO='"+IdProducto+"' and CIDALMACEN='5'");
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
    /**
     * Metodo para optener la fecha actual
     * @return
     */
    public String Fech() {
        try {
            SimpleDateFormat dtf=new SimpleDateFormat("yyyy-MM-dd");
            Calendar calendar=Calendar.getInstance();
            Date date=calendar.getTime();
            String fetch=dtf.format(date);
            return fetch;
        }catch (Exception ex){
            return "0";
        }
    }
}
