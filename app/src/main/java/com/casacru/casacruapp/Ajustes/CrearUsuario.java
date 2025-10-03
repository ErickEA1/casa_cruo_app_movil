package com.casacru.casacruapp.Ajustes;

import androidx.appcompat.app.AppCompatActivity;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;

public class CrearUsuario extends AppCompatActivity {
private EditText txtuser, txtpassword;
private Button btnCrear;
private int permAlmacen,PermCompras,permVentas;
private CheckBox rbCompras2,rbVentas2, rbAlmacen2;
private Context context;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crear_usuario);
        context=this;
        txtuser=(EditText) findViewById(R.id.txtuser);
        txtpassword=(EditText) findViewById(R.id.txtpassword);
        btnCrear=(Button) findViewById(R.id.btnAceptar);
        rbAlmacen2=(CheckBox) findViewById(R.id.rbAlmacen1);
        rbCompras2=(CheckBox) findViewById(R.id.rbCompras1);
        rbVentas2=(CheckBox) findViewById(R.id.rbVentas1);
        rbAlmacen2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(rbAlmacen2.isChecked()){
                    permAlmacen=1;
                }else{
                    permAlmacen=0;
                }

            }
        });
        rbVentas2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(rbVentas2.isChecked()){
                    permVentas=1;
                }else{
                    permVentas=0;
                }

            }
        });
        rbCompras2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(rbCompras2.isChecked()){
                    PermCompras=1;
                }else{
                    PermCompras=0;
                }

            }
        });
        btnCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Operaciones();
            }
        });
    }

    public void Insert() {
        DatabaseOpenHelper dbh = new DatabaseOpenHelper(context, "USUARIOS", null, 1);
        SQLiteDatabase database = dbh.getWritableDatabase();
        ContentValues registro=new ContentValues();
        registro.put("username",txtuser.getText().toString());
        registro.put("password", txtpassword.getText().toString());
        registro.put("permiso_Almacen", permAlmacen);
        registro.put("permiso_Ventas", permVentas);
        registro.put("permiso_Compras", PermCompras);

        database.insert("usuario",null, registro);
        database.close();
    }
    public void Update(){
        try {
            DatabaseOpenHelper dbh = new DatabaseOpenHelper(context, "USUARIOS", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();

            database.execSQL("UPDATE usuario SET password='" + txtpassword.getText().toString() + "', permiso_Almacen='" + permAlmacen + "',permiso_Ventas='" + permVentas + "', permiso_Compras='" + PermCompras + "' where username='" + txtuser.getText().toString() + "'");
            database.close();
        }catch (Exception e){
            String mensaje=e.getMessage();
        }
    }

    public void Operaciones(){
        try {
            DatabaseOpenHelper dbh = new DatabaseOpenHelper(context, "USUARIOS", null, 1);
            SQLiteDatabase database = dbh.getWritableDatabase();
            Cursor fila = database.rawQuery("select * from usuario where username='" + txtuser.getText().toString() + "'", null);
            if(fila.moveToNext()){
                Update();
            }else{
                Insert();
            }
            Toast.makeText(context,"Listo", Toast.LENGTH_SHORT).show();
        }catch (Exception e){
            String mensaje =e.getMessage();
        }

    }
}