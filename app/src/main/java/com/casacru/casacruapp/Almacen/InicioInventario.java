package com.casacru.casacruapp.Almacen;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.casacru.casacruapp.Dialog.DialogError;
import com.casacru.casacruapp.Dialog.DialogLogin;
import com.casacru.casacruapp.Dialog.DialogLoginVerificar;
import com.casacru.casacruapp.Dialog.DialogSelectAlmacen;
import com.casacru.casacruapp.General.Home;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseHelper;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class InicioInventario extends AppCompatActivity implements DialogLoginVerificar.Finalizo, DialogSelectAlmacen.Finalizo {
    private ImageButton btnInventario, btnReportes;
    private Button btnRInventarios;
    private Context context;
    private String IP, PUERTO, USUARIO, CONTRASEÑA, BD, AlmacenInventario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inicio_inventario);
        context = this;
        buscard();
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        btnInventario = (ImageButton) findViewById(R.id.button5);
        btnReportes = (ImageButton) findViewById(R.id.button6);
        btnRInventarios=(Button) findViewById(R.id.btnRInventario);
        btnInventario.setOnClickListener(Onclick);
        btnReportes.setOnClickListener(Onclick);
        btnRInventarios.setOnClickListener(Onclick);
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

    private View.OnClickListener Onclick = new View.OnClickListener() {
        @Override
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.button5:
                    Intent i = new Intent(context, ListadoInventario.class);
                    startActivity(i);
                    break;
                case R.id.button6:
                    Intent l = new Intent(context, ReportesInventarios.class);
                    startActivity(l);
                    break;
                case R.id.btnRInventario:
                    new DialogSelectAlmacen(context, InicioInventario.this);
            }
        }
    };

    /**
     * Busca los parametros dee conexion el la base de datos SQLite del aplicativo
     */
    public void buscard() {
        try {
            DatabaseHelper dbh = new DatabaseHelper(this, "Conexion", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();

            Cursor fila = database.rawQuery
                    ("select ip, puerto, contraseña, bd, idAlmacen,usuario from parametros where Id='1'", null);

            if (fila.moveToFirst()) {
                IP = (fila.getString(0));
                PUERTO = (fila.getString(1));
                USUARIO = (fila.getString(5));
                CONTRASEÑA = (fila.getString(2));
                BD = (fila.getString(3));
                database.close();
            } else {
                Toast.makeText(this, "No existen parametros", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception ex) {
            Toast.makeText(this, "No existen parametros", Toast.LENGTH_SHORT).show();
        }
    }


    public Connection conexionInventarios() {
        Connection conexion2 = null;
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("net.sourceforge.jtds.jdbc.Driver").newInstance();
            conexion2 = DriverManager.getConnection("jdbc:jtds:sqlserver://" + this.IP + ":" + this.PUERTO + ";databaseName=Inventarios;user=" + this.USUARIO + ";password=" + this.CONTRASEÑA + ";");
        } catch (Exception e) {
            new DialogError(context, "");
        }
        return conexion2;
    }

    public void EliminarRegistros() {
        try {
            String qry = "DELETE FROM tbl_Inventario" +
                    " WHERE ID_ALMACEN='" + AlmacenInventario + "'";
            PreparedStatement rs = conexionInventarios().prepareStatement(qry);

            rs.executeUpdate();
            rs.close();
        } catch (SQLException e) {
            Toast.makeText(context, "No se pudo eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void Resultado(Boolean res) {
        if (res) {
            EliminarRegistros();
        } else {
            Toast.makeText(context, "No se puedo eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void Resultado(String Id) {

        if (Id.equals("TIENDA DENGUI")) {
            AlmacenInventario = "8";
        } else if (Id.equals("TIENDA NOPALA")) {
            AlmacenInventario = "9";
        } else if (Id.equals("TIENDA PUEBLO NUEVO")) {
            AlmacenInventario = "11";
        } else if (Id.equals("ALMACEN DENGUI")) {
            AlmacenInventario = "1";
        } else if (Id.equals("TIENDA 61")) {
            AlmacenInventario = "2";
        } else if (Id.equals("LAGUNAS OAXACA")) {
            AlmacenInventario = "3";
        } else if (Id.equals("SANTO DOMINGO")) {
            AlmacenInventario = "5";
        } else if (Id.equals("MATIAS ROMERO")) {
            AlmacenInventario = "4";
        }
        new DialogLoginVerificar(context, InicioInventario.this);
    }

    }
