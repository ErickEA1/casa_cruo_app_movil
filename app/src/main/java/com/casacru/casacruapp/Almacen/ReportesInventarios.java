package com.casacru.casacruapp.Almacen;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.casacru.casacruapp.Adaptador.AdaptadorFolios;
import com.casacru.casacruapp.Dialog.DialogSelectArchivo;
import com.casacru.casacruapp.Interfaces.IExistenciaActual;
import com.casacru.casacruapp.Modelo.ModeloFolios;
import com.casacru.casacruapp.Modelo.ModeloGrupos;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseHelper;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;
import com.casacru.casacruapp.TareasAsync.TareaConsultarExistencia;

import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

public class ReportesInventarios extends AppCompatActivity implements DialogSelectArchivo.Finalizo, IExistenciaActual {
    private Context context;
    ArrayList<ModeloFolios> listaProductos = new ArrayList<ModeloFolios>();
    private RecyclerView folios;
    private ProgressBar PbCarga;
    private Button btnfech1, btnfech2, btnmostrar;
    private int dia, mes, anio;
    private EditText txtfech1, txtfech2, txtIdAlmacen;
    private String Almacen, Folio, UnidadM, ExistenciaActual, AlmacenB, IdProducto, UltimoCosto, Grupo, IdGrupo;
    private String IP, PUERTO, USUARIO, CONTRASEÑA, BD, idAlma;
    private ArrayList<String> liscaCodigos = new ArrayList<>();
    private ArrayList<String> liscaCodigosNoExisten = new ArrayList<>();
    ArrayList<ModeloGrupos> listaClass1 = new ArrayList<ModeloGrupos>();
    ArrayList<ModeloGrupos> listaUnidadesMedida = new ArrayList<ModeloGrupos>();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes_inventarios);
        try {
            Toolbar toolbar = findViewById(R.id.toolbar);
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            context = this;
            PbCarga=findViewById(R.id.PBCarga);
            btnfech1 = findViewById(R.id.button8);
            btnfech2 = findViewById(R.id.button7);
            txtfech1 = findViewById(R.id.txtfech1);
            txtfech2 = findViewById(R.id.txtfech2);
            txtIdAlmacen = findViewById(R.id.txtIdAlmacen);
            btnmostrar = findViewById(R.id.btnMostrar);
            btnfech2.setOnClickListener(onclick);
            btnfech1.setOnClickListener(onclick);
            folios = (RecyclerView) findViewById(R.id.folios);
            folios.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
            ListarFolios();
            buscard("1");
            llenarSpinner();
            consultarUnidadMedida();
            Fecha();
            btnmostrar.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    idAlma = txtIdAlmacen.getText().toString();
                    ConsultaIdAlmacen();
                    CrearArchivoExcelSobrantes();
                    ExcelNoContado();
                }
            });
        } catch (Exception ex) {

        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                finish();
                break;

        }
        return super.onOptionsItemSelected(item);
    }

    public View.OnClickListener onclick = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            final Calendar c = Calendar.getInstance();
            switch (v.getId()) {
                case R.id.button7:

                    dia = c.get(Calendar.DAY_OF_MONTH);
                    mes = c.get(Calendar.MONTH);
                    anio = c.get(Calendar.YEAR);

                    DatePickerDialog fecha = new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {
                        @SuppressLint("SetTextI18n")
                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            txtfech2.setText(""+(month + 1)+ "-" + dayOfMonth + "-" + year+"");
                        }
                    }, dia, mes, anio);
                    fecha.show();


                    break;
                case R.id.button8:
                    dia = c.get(Calendar.DAY_OF_MONTH);
                    mes = c.get(Calendar.MONTH);
                    anio = c.get(Calendar.YEAR);

                    DatePickerDialog fecha2 = new DatePickerDialog(context, new DatePickerDialog.OnDateSetListener() {

                        @Override
                        public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                            txtfech1.setText(""+(month + 1)+ "-" + dayOfMonth + "-" + year+"");
                        }
                    }, dia, mes, anio);
                    fecha2.show();
                    break;
            }
        }
    };

    public void ListarFolios() {
        try {
            DatabaseOpenHelper dbh = new DatabaseOpenHelper(this, "Folios", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();
            listaProductos.clear();

            Cursor fila = database.rawQuery("select Id, Folio, Almacen from folios", null);
            if (fila.moveToFirst()) {
                do {
                    listaProductos.add(new ModeloFolios(fila.getInt(0),fila.getString(1), fila.getString(2)));
                } while (fila.moveToNext());
            }
            database.close();
            AdaptadorFolios adapter = new AdaptadorFolios(listaProductos, context, new AdaptadorFolios.OnItemClickListenerr() {
                @Override
                public void onItemClick(ModeloFolios item) {
                    Almacen = item.getAlmacen();
                    Folio = item.getFolio();
                }
                @Override
                public void onItemClick2(ModeloFolios model, boolean res, int index){

                }
            });
            folios.setAdapter(adapter);
        } catch (Exception ex) {
            Toast.makeText(context, "Error: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }


    public void CrearArchivoExcelSobrantes() {
        try {
            Workbook workbook = new HSSFWorkbook();
            org.apache.poi.ss.usermodel.Cell celda = null;
            org.apache.poi.ss.usermodel.Cell celda1 = null;
            org.apache.poi.ss.usermodel.Cell celda2 = null;

            CellStyle cellStyle = workbook.createCellStyle();
            cellStyle.setFillForegroundColor(HSSFColor.DARK_BLUE.index);
            cellStyle.setFillPattern(HSSFCellStyle.SOLID_FOREGROUND);

            Sheet sheet = null;
            Sheet sheet1 = null;
            Sheet sheet2 = null;

            sheet = workbook.createSheet("Existencias FALTANTES");
            sheet1 = workbook.createSheet("Existencias SOBRANTES");
            sheet2 = workbook.createSheet("INVENTARIO GENERAL");

            Row row = null;
            Row row1 = null;
            Row row2 = null;

            row = sheet.createRow(0);
            row1 = sheet1.createRow(0);
            row2 = sheet2.createRow(0);


            /**
             *   Archivo Existencias FALTANTES
             */

            celda = row.createCell(0);
            celda.setCellValue("CODIGO");

            celda = row.createCell(1);
            celda.setCellValue("DESCRIPCION");

            celda = row.createCell(2);
            celda.setCellValue("UNIDAD DE MEDIDA");

            celda = row.createCell(3);
            celda.setCellValue("EXISTENCIA ACTUAL");

            celda = row.createCell(4);
            celda.setCellValue("EXISTENCIA CONTADA");

            celda = row.createCell(5);
            celda.setCellValue("DIFERENCIA");

            celda = row.createCell(6);
            celda.setCellValue("COSTO UNITARIO");

            celda = row.createCell(7);
            celda.setCellValue("COSTO");

            celda = row.createCell(8);
            celda.setCellValue("GRUPO");

            celda = row.createCell(9);
            celda.setCellValue("USUARIO");

            /**
             *    Archivo existencias SOBRANTES
             */

            celda1 = row1.createCell(0);
            celda1.setCellValue("CODIGO");

            celda1 = row1.createCell(1);
            celda1.setCellValue("DESCRIPCION");

            celda1 = row1.createCell(2);
            celda1.setCellValue("UNIDAD DE MEDIDA");

            celda1 = row1.createCell(3);
            celda1.setCellValue("EXISTENCIA ACTUAL");

            celda1 = row1.createCell(4);
            celda1.setCellValue("EXISTENCIA CONTADA");

            celda1 = row1.createCell(5);
            celda1.setCellValue("DIFERENCIA");

            celda1 = row1.createCell(6);
            celda1.setCellValue("COSTO UNITARIO");

            celda1 = row1.createCell(7);
            celda1.setCellValue("COSTO");

            celda1 = row1.createCell(8);
            celda1.setCellValue("GRUPO");

            celda1 = row1.createCell(9);
            celda1.setCellValue("USUARIO");

            /**
             *  Archivo Inventario General
             */

            celda2 = row2.createCell(0);
            celda2.setCellValue("CODIGO");

            celda2 = row2.createCell(1);
            celda2.setCellValue("DESCRIPCION");

            celda2 = row2.createCell(2);
            celda2.setCellValue("UNIDAD DE MEDIDA");

            celda2 = row2.createCell(3);
            celda2.setCellValue("EXISTENCIA ACTUAL");

            celda2 = row2.createCell(4);
            celda2.setCellValue("EXISTENCIA CONTADA");

            celda2 = row2.createCell(5);
            celda2.setCellValue("DIFERENCIA");

            celda2 = row2.createCell(6);
            celda2.setCellValue("COSTO UNITARIO");

            celda2 = row2.createCell(7);
            celda2.setCellValue("COSTO");

            celda2 = row2.createCell(8);
            celda2.setCellValue("GRUPO");

            celda2 = row2.createCell(9);
            celda2.setCellValue("USUARIO");


            /**
             * Consulta a la base de datos SQLITE
             */
String fecha1=txtfech1.getText().toString();
String fecha2=txtfech2.getText().toString();
            Statement stm = conexion2().createStatement();
            ResultSet fila = stm.executeQuery("SELECT CODIGO, NOMBRE_PRODUCTO, UNIDAD_MEDIDA, EXISTENCIA_ACTUAL,EXISTENCIA_CONTADO, COSTO,GRUPO,USUARIO FROM tbl_Inventario where ID_ALMACEN='" + txtIdAlmacen.getText().toString() + "' and (FECHA BETWEEN '"+fecha1+"' and '"+fecha2+"')");
            double TInventarioFaltante = 0, TinventarioGeneral = 0, TInventarioSobrante = 0;
            int filaSobrantes = 0, filaFaltantes = 0, filaGeneral = 0;
            int l = 1, l1 = 1, l2 = 1;


            while (fila.next()) {
                if (Double.parseDouble(fila.getString(4)) > Double.parseDouble(fila.getString(5))) {
                    int i = 0;
                    row = sheet.createRow(l);

                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(1));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(2));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(3));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(4));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(5));

                    i++;
                    String diferencia = String.valueOf(Double.parseDouble(fila.getString(4)) - Double.parseDouble(fila.getString(5)));
                    celda = row.createCell(i);
                    celda.setCellValue(diferencia);

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(6));

                    i++;
                    double Total = (Double.parseDouble(diferencia) * Double.parseDouble(fila.getString(6)));
                    celda = row.createCell(i);
                    celda.setCellValue(String.valueOf(Total));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(7));

                    i++;
                    celda = row.createCell(i);
                    celda.setCellValue(fila.getString(8));

                    TInventarioFaltante -= Total;
                    l++;
                    filaFaltantes = l;

                }


                if (Double.parseDouble(fila.getString(4)) < Double.parseDouble(fila.getString(5))) {
                    int i = 0;
                    row1 = sheet1.createRow(l1);

                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(1));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(2));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(3));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(4));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(5));

                    String diferencia = String.valueOf(Double.parseDouble(fila.getString(5)) - Double.parseDouble(fila.getString(4)));
                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(diferencia);

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(6));

                    i++;
                    double Total = (Double.parseDouble(diferencia) * Double.parseDouble(fila.getString(6)));
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(String.valueOf(Total));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(7));

                    i++;
                    celda1 = row1.createCell(i);
                    celda1.setCellValue(fila.getString(8));

                    TInventarioSobrante += Total;
                    l1++;
                    filaSobrantes = l1;
                }

                int i = 0;
                row2 = sheet2.createRow(l2);
                liscaCodigos.add(fila.getString(1));
                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(1));
                i++;

                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(2));
                i++;

                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(3));
                i++;

                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(4));
                i++;

                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(5));

                i++;
                String diferencia = "0";
                if (Double.parseDouble(fila.getString(4)) < Double.parseDouble(fila.getString(5))) {
                    diferencia = String.valueOf(Double.parseDouble(fila.getString(5)) - Double.parseDouble(fila.getString(4)));
                    double Total = ((Double.parseDouble(diferencia)) * (Double.parseDouble(fila.getString(6))));
                    TinventarioGeneral += Total;

                } else if (Double.parseDouble(fila.getString(4)) > Double.parseDouble(fila.getString(5))) {
                    diferencia = String.valueOf(Double.parseDouble(fila.getString(4)) - Double.parseDouble(fila.getString(5)));
                    double Total = ((Double.parseDouble(diferencia)) * (Double.parseDouble(fila.getString(6))));
                    TinventarioGeneral -= Total;
                }
                celda2 = row2.createCell(i);
                celda2.setCellValue(diferencia);

                i++;
                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(6));

                i++;
                double Total = (Double.parseDouble(diferencia)) * (Double.parseDouble(fila.getString(6)));
                celda2 = row2.createCell(i);
                celda2.setCellValue(String.valueOf(Total));

                i++;
                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(7));

                i++;
                celda2 = row2.createCell(i);
                celda2.setCellValue(fila.getString(8));

                l2++;
                filaGeneral = l2;

            }
            stm.close();

            row = sheet.createRow(filaFaltantes + 1);
            celda = row.createCell(10);
            celda.setCellValue("TOTAL INVENTARIO:");

            celda = row.createCell(11);
            celda.setCellValue("$ " + TInventarioFaltante);

            row1 = sheet1.createRow(filaSobrantes + 1);
            celda1 = row1.createCell(10);
            celda1.setCellValue("TOTAL INVENTARIO:");

            celda1 = row1.createCell(11);
            celda1.setCellValue("$ " + TInventarioSobrante);

            row2 = sheet2.createRow(filaGeneral + 1);
            celda2 = row2.createCell(10);
            celda2.setCellValue("TOTAL INVENTARIO:");

            celda2 = row2.createCell(11);
            celda2.setCellValue("$ " + TinventarioGeneral);


            String pdfPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).toString();
            File file2 = new File(pdfPath, "Inventario Almacen " + txtIdAlmacen.getText().toString() +" "+fecha1+"-"+fecha2+".xls");
            FileOutputStream outputStream = null;

            try {
                outputStream = new FileOutputStream(file2);
                workbook.write(outputStream);
                Toast.makeText(context, "Documento 1 creado", Toast.LENGTH_SHORT).show();

            } catch (Exception ex) {
                Toast.makeText(context, ex.getMessage(), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void ExcelNoContado() {
        new TareaConsultarExistencia(ReportesInventarios.this,conexion(),AlmacenB,context,liscaCodigos,anio,mes,listaClass1, listaUnidadesMedida).execute();
    }

    public void llenarSpinner(){
        try {
            listaClass1.add(new ModeloGrupos("000","*","SELECCIONA UN GRUPO"));

            Statement stm = conexion().createStatement();
            String consulta="SELECT CIDVALORCLASIFICACION,CCODIGOVALORCLASIFICACION,CVALORCLASIFICACION FROM admClasificacionesValores WHERE CIDCLASIFICACION='"+25+"'";
            ResultSet rs = stm.executeQuery(consulta);

            while (rs.next()) {
                listaClass1.add(new ModeloGrupos(String.valueOf(rs.getString(1)),rs.getString(2), rs.getString(3)));
            }
        stm.close();
        } catch (SQLException e) {
            Toast.makeText(getApplicationContext(),"Error spinner Grupos", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Realiza la conexion al servidor con la base de datos adDENGUI2019
     *
     * @return
     */
    public Connection conexion2() {
        Connection conexion2 = null;
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("net.sourceforge.jtds.jdbc.Driver").newInstance();
            conexion2 = DriverManager.getConnection("jdbc:jtds:sqlserver://" + this.IP + ":" + this.PUERTO + ";databaseName=Inventarios;user=" + this.USUARIO + ";password=" + this.CONTRASEÑA + ";");
        } catch (Exception e) {
        }
        return conexion2;
    }

    public Connection conexion() {
        Connection conexion2 = null;
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("net.sourceforge.jtds.jdbc.Driver").newInstance();
            conexion2 = DriverManager.getConnection("jdbc:jtds:sqlserver://" + this.IP + ":" + this.PUERTO + ";databaseName=" + this.BD + ";user=" + this.USUARIO + ";password=" + this.CONTRASEÑA + ";");
        } catch (Exception e) {
        }
        return conexion2;
    }

    /**
     * Busca los parametros de conexion el la base de datos SQLite del aplicativo
     */
    public void buscard(String Id) {
        try {
            DatabaseHelper dbh = new DatabaseHelper(this, "Conexion", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();

            Cursor fila = database.rawQuery
                    ("select ip, puerto, contraseña, bd, idAlmacen,usuario from parametros where Id="+Id+"", null);

            if (fila.moveToFirst()) {
                IP = (fila.getString(0));
                PUERTO = (fila.getString(1));
                USUARIO = (fila.getString(5));
                CONTRASEÑA = (fila.getString(2));
                BD = (fila.getString(3));

                database.close();
            } else {
                Toast.makeText(this, "No existen parametros de dengui", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ex) {
            Toast.makeText(this, "No existen parametros", Toast.LENGTH_SHORT).show();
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
     * Este metodo realiza una consulta al servidor para obtener la unidad de medida del producto.
     */
    public void consultarUnidadMedida() {
        try {
            Statement stm = conexion().createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDUNIDAD,CABREVIATURA,CNOMBREUNIDAD FROM admUnidadesMedidaPeso");
            while (rs.next()) {
                listaUnidadesMedida.add(new ModeloGrupos(rs.getString(1),rs.getString(2),rs.getString(3))) ;
            }
            stm.close();
        } catch (SQLException e) {
            Toast.makeText(getApplicationContext(), "No existe unidad de medida", Toast.LENGTH_SHORT).show();
        }
    }

    public void existenciaAlmacen1() {
        try {
            String entradasp = "", salidasp = "", ejercicio = "";
            ejercicio = getEjercicio();
            Statement stm1 = conexion().createStatement();
            ResultSet rs = stm1.executeQuery("SELECT CENTRADASPERIODO" + mes + ", CSALIDASPERIODO" + mes + " from admExistenciaCosto " +
                    "WHERE CIDEJERCICIO='" + ejercicio + "' and CIDPRODUCTO='" + IdProducto + "' and CIDALMACEN='" + AlmacenB + "'");
            if (rs.next()) {
                entradasp = rs.getString(1);
                salidasp = rs.getString(2);
            } else {
                entradasp = "0.0";
                salidasp = "0.0";
            }
            float entradas = Float.parseFloat(entradasp);
            float salidas = Float.parseFloat(salidasp);
            float total = (entradas) - (salidas);
            String Existencia = String.valueOf(total);
            ExistenciaActual = Existencia;
            stm1.close();
        } catch (Exception ex) {
String Mensaje=ex.getMessage();
        }
    }

    public void ConsultaIdAlmacen() {
        try {
            Statement stm = conexion().createStatement();
            ResultSet rs = stm.executeQuery("SELECT CIDALMACEN FROM admAlmacenes WHERE CCODIGOALMACEN='" + idAlma + "'");
            if (rs.next()) {
                AlmacenB = rs.getString(1);
            }
            //Toast.makeText(context, AlmacenB, Toast.LENGTH_SHORT).show();
            stm.close();
        } catch (Exception ex) {
            // Toast.makeText(context, ex.getMessage(), Toast.LENGTH_SHORT).show();

        }
    }

    /**
     * Consulta el ejercicio al que corresponde la fecha actual
     *
     * @return
     */
    public String getEjercicio() {
        String ejercicio = "";
        try {
            Statement stm = conexion().createStatement();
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


    /*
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

            anio = Integer.parseInt(String.valueOf(calendar.get(Calendar.YEAR)));
            int month = (calendar.get(Calendar.MONTH))+1;
            mes= Integer.parseInt(String.valueOf(month));

        }catch (Exception ex){

        }
    }

    public void ConsultaCosto() {
        try {
            UltimoCosto="0";
            Statement stm4 = conexion().createStatement();
            String consultaCC = "SELECT TOP 1 CULTIMOCOSTOH FROM admCostosHistoricos WHERE CIDPRODUCTO='" + IdProducto + "' and CIDALMACEN='" + AlmacenB + "' ORDER BY CIDCOSTOH DESC";
            ResultSet rsCC = stm4.executeQuery(consultaCC);

            if (rsCC.next()) {
                UltimoCosto = rsCC.getString(1);
            }
            stm4.close();
        } catch (SQLException e) {
            Toast.makeText(getApplicationContext(), "No existe ultimo costo", Toast.LENGTH_SHORT).show();
        }
    }

    public void ConsultarGrupo() {
        try {
            Statement stm = conexion().createStatement();
            ResultSet rs = stm.executeQuery("SELECT CCODIGOVALORCLASIFICACION FROM admClasificacionesValores WHERE CIDVALORCLASIFICACION='" + IdGrupo + "' and CIDCLASIFICACION='" + 25 + "'");
            if (rs.next()) {
                Grupo = rs.getString(1);
            }
            stm.close();
        } catch (SQLException e) {
            String Mensaje = e.getMessage();
        }
    }
    public String newFecha(String fecha){
        String Newfecha="";
        try {
            String fechaEntera = fecha;
            //transforma la cadena en un tipo date
            Date miFecha = new SimpleDateFormat("dd/MM/yyyy").parse(fechaEntera);

            //creo un calendario
            Calendar calendario = Calendar.getInstance();
            //establezco mi fecha
            calendario.setTime(miFecha);

            //obtener el año
            int anio = calendario.get(Calendar.YEAR);
            //obtener el mes (0-11 ::: enero es 0 y diciembre es 11)
            int mes = calendario.get(Calendar.MONTH);
            //obtener el dia del mes (1-31)
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            Newfecha=mes+"-"+ dia +"-"+ anio;

            //...mas campos...

        } catch (Exception ex) {
            //manejar excepcion
        }
        return Newfecha;
    }

    @Override
    public void proggresbarr(boolean status) {
        if(status){
            btnmostrar.setEnabled(false);
            PbCarga.setVisibility(VISIBLE);
        }else{
            btnmostrar.setEnabled(true);
            PbCarga.setVisibility(GONE);
        }
    }

    @Override
    public void ResultadoArchivo(Boolean res) {

    }
}