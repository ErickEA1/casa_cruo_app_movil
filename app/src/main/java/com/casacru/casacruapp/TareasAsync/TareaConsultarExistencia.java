package com.casacru.casacruapp.TareasAsync;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import com.casacru.casacruapp.Interfaces.IExistenciaActual;
import com.casacru.casacruapp.Modelo.ModeloGrupos;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class TareaConsultarExistencia extends AsyncTask<Object,Void,String> {
private Connection con;
private IExistenciaActual existenciaActual;
private String ExistenciaActual, UltimoCosto, IdGrupo, UnidadM,Grupo, IdProducto,IdAlmacen;
private Context context;
private ArrayList<String> liscaCodigos = new ArrayList<>();
private ArrayList<ModeloGrupos> listaClass1 = new ArrayList<ModeloGrupos>();
private ArrayList<ModeloGrupos> listaUnidadesMedida = new ArrayList<ModeloGrupos>();
private int anio,mes;

    public TareaConsultarExistencia(IExistenciaActual _existenciaActual,Connection con, String idAlmacen, Context context, ArrayList<String> liscaCodigos, int anio, int mes, ArrayList<ModeloGrupos> listaClasificacion, ArrayList<ModeloGrupos> ListaUnidadesMedida) {
        this.con = con;
        this.existenciaActual=_existenciaActual;
        IdAlmacen = idAlmacen;
        this.context = context;
        this.liscaCodigos = liscaCodigos;
        this.anio = anio;
        this.mes = mes;
        this.listaClass1=listaClasificacion;
        this.listaUnidadesMedida=ListaUnidadesMedida;
    }

    @Override
    protected void onPreExecute() {
        existenciaActual.proggresbarr(true);
    }
    @Override
    protected String doInBackground(Object... objects) {
        Workbook workbook = new HSSFWorkbook();
        org.apache.poi.ss.usermodel.Cell celda3 = null;
        Sheet sheet3 = null;
        sheet3 = workbook.createSheet("NO CONTADOS");
        Row row3 = null;
        row3 = sheet3.createRow(0);
        /**
         *  Archivo Inventario No Contado
         */

        celda3 = row3.createCell(0);
        celda3.setCellValue("CODIGO");

        celda3 = row3.createCell(1);
        celda3.setCellValue("DESCRIPCION");

        celda3 = row3.createCell(2);
        celda3.setCellValue("UNIDAD DE MEDIDA");

        celda3 = row3.createCell(3);
        celda3.setCellValue("COSTO UNITARIO");

        celda3 = row3.createCell(4);
        celda3.setCellValue("GRUPO");

        celda3 = row3.createCell(5);
        celda3.setCellValue("USUARIO");

        celda3 = row3.createCell(6);
        celda3.setCellValue("EXISTENCIA ACTUAL");

        celda3 = row3.createCell(7);
        celda3.setCellValue("COSTO TOTAL");

        double TInventarioSinContar = 0;
        int filaSinContar = 0;
        int l3 = 1;
        try {
            String Consulta = "SELECT "+
                    "p.CCODIGOPRODUCTO," +
                    "p.CNOMBREPRODUCTO," +
                    "p.CIDUNIDADBASE," +
                    "p.CIDVALORCLASIFICACION1," +
                    "p.CIDPRODUCTO," +
                    "ec.CENTRADASPERIODO"+ mes +" AS EntradasDelMes," +
                    "ec.CSALIDASPERIODO"+mes+" AS SalidasDelMes," +
                    "(ec.CENTRADASPERIODO"+mes+" - ec.CSALIDASPERIODO"+mes+") AS ExistenciaActual," +
                    "ec.CIDALMACEN," +
                    "e.CEJERCICIO," +
                    "ch.CULTIMOCOSTOH " +
                    "FROM" +
                    " admProductos p " +
                    " INNER JOIN " +
                    " admExistenciaCosto ec ON p.CIDPRODUCTO = ec.CIDPRODUCTO " +
                    " INNER JOIN " +
                    " admEjercicios e ON ec.CIDEJERCICIO = e.CIDEJERCICIO " +
                    "LEFT JOIN " +
                    "(SELECT CIDPRODUCTO, CIDALMACEN, MAX(CULTIMOCOSTOH) AS CULTIMOCOSTOH " +
                    "FROM admCostosHistoricos WHERE CIDALMACEN='"+IdAlmacen+"'"+
                    " GROUP BY CIDPRODUCTO, CIDALMACEN) ch ON p.CIDPRODUCTO = ch.CIDPRODUCTO AND ec.CIDALMACEN = ch.CIDALMACEN" +
                    " WHERE " +
                    " e.CEJERCICIO = '"+anio+"'" +
                    " AND ec.CIDALMACEN = '"+IdAlmacen+"'" +
                    " AND p.CSTATUSPRODUCTO='1'" +
                    " AND (ec.CENTRADASPERIODO"+mes+" - ec.CSALIDASPERIODO"+mes+") > 0;";
            Statement stm3 = con.createStatement();
            ResultSet rst = stm3.executeQuery(Consulta);
            while (rst.next()) {
                UnidadM = ObtenerUnidadMedida(rst.getString(3));
                Grupo = ObtenerGrupo(rst.getString(4));
                IdProducto = rst.getString(5);
                boolean Existe = liscaCodigos.contains(rst.getString(1));
                if (Existe) {
                    String mensaje = "Existe";
                } else {
                  try {
                      //existenciaAlmacen1();
                      if (!rst.getString(8).equals("0.0")) {
                          int o = 0;
                          row3 = sheet3.createRow(l3);
                         // String ExistenciaConsultadaActual = this.ExistenciaActual;
                         // ConsultaCosto();
                          celda3 = row3.createCell(o);
                          celda3.setCellValue(rst.getString(1));
                          o++;

                          celda3 = row3.createCell(o);
                          celda3.setCellValue(rst.getString(2));
                          o++;

                          celda3 = row3.createCell(o);
                          celda3.setCellValue(UnidadM);
                          o++;

                          celda3 = row3.createCell(o);
                          celda3.setCellValue(rst.getString(11));

                          o++;
                          celda3 = row3.createCell(o);
                          celda3.setCellValue(Grupo);

                          o++;
                          celda3 = row3.createCell(o);
                          celda3.setCellValue("null");

                          o++;
                          celda3 = row3.createCell(o);
                          celda3.setCellValue(rst.getString(8));

                          o++;
                          double Total1 = (Double.parseDouble(rst.getString(8))) * (Double.parseDouble(rst.getString(11)));
                          celda3 = row3.createCell(o);
                          celda3.setCellValue(String.valueOf(Total1));
                          TInventarioSinContar += Total1;

                          l3++;
                          filaSinContar = l3;
                          Log.d("data:",rst.getString(2).toString());
                      }
                  }catch (Exception e){
                      String msg= e.getMessage().toString();
                  }

                }
            }


            stm3.close();
            row3 = sheet3.createRow(filaSinContar + 1);
            celda3 = row3.createCell(10);
            celda3.setCellValue("TOTAL SIN CONTAR:");

            celda3 = row3.createCell(11);
            celda3.setCellValue("$ " + TInventarioSinContar);


           createExcelFile(context, workbook, IdAlmacen);


        } catch (Exception e) {
            String Mensaje = e.getMessage();
        }
        return "listo";
    }
    @Override
    protected void onPostExecute(String s) {
        existenciaActual.proggresbarr(false);
    }


    private void createExcelFile(Context context, Workbook workbook, String IdAlmacen) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 y superior: Uso de MediaStore
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, "Inventario Sin Contar Almacen " + IdAlmacen + ".xls");
            values.put(MediaStore.MediaColumns.MIME_TYPE, "application/vnd.ms-excel");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri fileUri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

            try (OutputStream outputStream = context.getContentResolver().openOutputStream(fileUri)) {
                workbook.write(outputStream);
                // Mensaje de éxito o alguna otra forma de indicación
                Toast.makeText(context, "Listo", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                // Manejo de errores
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else {
            // Android 9 (Pie) o inferior: Método tradicional
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, "Inventario Sin Contar Almacen " + IdAlmacen + ".xls");

            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                workbook.write(outputStream);
                // Mensaje de éxito o alguna otra forma de indicación
                Toast.makeText(context,"Listo", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
                // Manejo de errores
            }
        }
    }

    public String ObtenerGrupo(String IdGrupo){
        String G="";
        for(int i=0; i<listaClass1.size(); i++){
            if(listaClass1.get(i).getIdGrupo().equals(IdGrupo)){
                G=listaClass1.get(i).getCodGrupo();
            }
        }
        return G;
    }

    public String ObtenerUnidadMedida(String IdUnidad){
        String G="";
        for(int i=0; i<listaUnidadesMedida.size(); i++){
            if(listaUnidadesMedida.get(i).getIdGrupo().equals(IdUnidad)){
                G=listaUnidadesMedida.get(i).getCodGrupo();
            }
        }
        return G;
    }


    /**
     * Consulta el ejercicio al que corresponde la fecha actual
     *
     * @return
     */
    public String getEjercicio() {
        String ejercicio = "";
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDEJERCICIO FROM admEjercicios where CEJERCICIO='" + anio + "'");

            if (rs.next()) {
                ejercicio = rs.getString(1);
            }
            stm.close();
            return ejercicio;
        } catch (SQLException e) {
            //    Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
        return ejercicio;
    }

}
