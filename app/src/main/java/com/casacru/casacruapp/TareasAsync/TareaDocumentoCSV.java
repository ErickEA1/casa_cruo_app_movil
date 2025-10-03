package com.casacru.casacruapp.TareasAsync;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Environment;
import android.widget.Toast;

import com.casacru.casacruapp.Compras.SolicitudDeCompra;
import com.casacru.casacruapp.Conexion.Conexiones;
import com.casacru.casacruapp.Modelo.DtoProductos;
import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TareaDocumentoCSV extends AsyncTask<Object,Void,String> {
   private ArrayList<DtoProductos> lista;
   private Connection con;
   private Context context;
   private String IdUnidadBase;


    public TareaDocumentoCSV(ArrayList<DtoProductos> lista, Connection con, Context context) {
        this.lista = lista;
        this.con = con;
        this.context = context;
    }

    @Override
    protected void onPreExecute() {

    }

    @Override
    protected String doInBackground(Object... objects) {
try{
        String pdfPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
        File archivo=new File(pdfPath, "Solicitud csv.csv");
        OutputStream outputStream=new FileOutputStream(archivo);

        CSVWriter writer = null;
        writer =new CSVWriter(new FileWriter(archivo));
        List<String[]> data =new ArrayList<String[]>();
        data.add(new String[]{"CODIGO", "CANTIDAD"});
        for(int x=0; x<lista.size();x++){
            String CodAlterno=consultarCodProd(lista.get(x).getCodigoProducto());
            String UnidadM=consultarUnidadMedida(IdUnidadBase);
            data.add(new String[]{CodAlterno, lista.get(x).getCantidad()});
        }
        writer.writeAll(data);
        writer.close();
    }catch (Exception e){
        Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
    }
        return null;
    }

    @Override
    protected void onPostExecute(String IdProducto) {
        Toast.makeText(context, "Documento creado",Toast.LENGTH_SHORT).show();
    }

    /**
     * Consultar el id y nombre del producto escaneado del almacen dengui, tienda dengui, tienda nopala
     */
    public String consultarCodProd(String Cod) {
        String CodAlterno="";
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CCODALTERN,CIDUNIDADBASE FROM admProductos where CCODIGOPRODUCTO='" + Cod + "'");
            if (rs.next()) {
                CodAlterno=rs.getString(1);
                IdUnidadBase=rs.getString(2);
            }
        } catch (Exception e) {

        }
        return CodAlterno;
    }
    /**
     * Este metodo realiza una consulta al servidor para obtener la unidad de medida del producto.
     */
    public String consultarUnidadMedida(String IDUnidadM){
        String UnidadM="";
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CABREVIATURA FROM admUnidadesMedidaPeso where CIDUNIDAD='" + IDUnidadM + "'");

            if (rs.next()) {
                UnidadM=rs.getString(1);
            }
        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(), "No existe", Toast.LENGTH_SHORT).show();
        }
        return UnidadM;
    }

}
