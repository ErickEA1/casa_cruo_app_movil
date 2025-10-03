package com.casacru.casacruapp.TareasAsync;

import android.content.Context;
import android.os.AsyncTask;
import android.widget.TextView;
import android.widget.Toast;

import com.casacru.casacruapp.Dialog.DialogErrorProducto;
import com.casacru.casacruapp.Interfaces.IInventarios;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class TareaInformacionProducto extends AsyncTask<Object,Void,String>{
    private String mes,anio,IdProducto,Grupo,IdGrupo,CodProd;
    private String IDUnidadM, UnidadM, AlmacenInventario,AlmacenB,UltimoCosto,ExistenciaActual,ExistenciaContada;
    private TextView txtcodpro,CnomProd,txtExistenciaActua;
    private Connection con;
    private Context context;
    private IInventarios inventarios;


    public TareaInformacionProducto(String codProd, String almacenInventario, Connection con, Context context, IInventarios inventarios) {
        CodProd = codProd;
        AlmacenInventario = almacenInventario;
        this.con = con;
        this.context = context;
        this.inventarios = inventarios;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected String doInBackground(Object... objects) {
        Fecha();
        consultarIdProducto();
        ConsultaIdAlmacen();
        consultarUnidadMedida();
        ConsultarGrupo();
        existenciaAlmacen1();
        return "listo";
    }

    @Override
    protected void onPostExecute(String s) {
        super.onPostExecute(s);
    }


    public void ConsultarGrupo(){
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CCODIGOVALORCLASIFICACION FROM admClasificacionesValores WHERE CIDVALORCLASIFICACION='" + IdGrupo + "' and CIDCLASIFICACION='" + 25 + "'");
            if(rs.next()){
                Grupo=rs.getString(1);
            }

        }catch (SQLException e){
            String Mensaje=e.getMessage();
        }

    }

    /**
     * Este metodo realiza la consulta de la existencia de un producto que ya haya sido registrado previamente
     * en caso de no tener un producto registrado con el mismo codigo no traera nada.
     */
    public void existenciContada() {
        try {
            Statement stm = con.createStatement();
            String consulta="SELECT EXISTENCIA_CONTADO FROM tbl_Inventario WHERE CODIGO='" + txtcodpro.getText().toString()+"' and ID_ALMACEN='"+AlmacenInventario+"'";
            ResultSet rs = stm.executeQuery(consulta);
            if (rs.next()) {
                ExistenciaContada=(String.valueOf(rs.getString(1)));
            }
            stm.close();
        }catch (Exception ex){
            String Mensaje=ex.getMessage();
            Toast.makeText(context, Mensaje,Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Consultar el id y nombre del producto escaneado del almacen dengui, tienda dengui, tienda nopala
     */
    public void consultarIdProducto(){
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDPRODUCTO, CNOMBREPRODUCTO,CIDUNIDADBASE,CIDVALORCLASIFICACION1 FROM admProductos where CCODIGOPRODUCTO='" + txtcodpro.getText().toString() + "'");
            if (rs.next()) {
                IdProducto = rs.getString(1);
                CnomProd.setText(rs.getString(2));
                IDUnidadM= rs.getString(3);
                IdGrupo=rs.getString(4);
            }else{
                new DialogErrorProducto(context);
            }

            Statement stm4 = con.createStatement();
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
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CABREVIATURA FROM admUnidadesMedidaPeso where CIDUNIDAD='" + IDUnidadM + "'");

            if (rs.next()) {
                UnidadM=rs.getString(1);
            }
        } catch (SQLException e) {
            //Toast.makeText(getApplicationContext(), "No existe", Toast.LENGTH_SHORT).show();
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
            Statement stm = con.createStatement();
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
            Statement stm = con.createStatement();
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

    /**
     *  Este metodo realiza una consulta para saber el id del alamcen seleccionado
     */
    public void ConsultaIdAlmacen() {
        try {
            Statement stm = con.createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDALMACEN FROM admAlmacenes WHERE CCODIGOALMACEN='"+AlmacenInventario+"'");
            if (rs.next()) {
                AlmacenB=rs.getString(1);
            }
        }catch(Exception ex){
        }
    }


}
