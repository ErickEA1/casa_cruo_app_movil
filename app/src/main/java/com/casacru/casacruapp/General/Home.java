package com.casacru.casacruapp.General;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.casacru.casacruapp.Ajustes.menuAjustes;
import com.casacru.casacruapp.Almacen.Inicio;
import com.casacru.casacruapp.Compras.InicioCompras;
import com.casacru.casacruapp.Dialog.DialogLogin;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;
import com.casacru.casacruapp.Ventas.InicioVentas;


public class Home extends AppCompatActivity implements DialogLogin.Finalizo {
int requestcode=200;
String user;
private ImageButton btnAlmacen,btnVentas,btnCompras;
Context context;

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Toolbar toolbar= findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        btnAlmacen=(ImageButton) findViewById(R.id.btnAlmacen);
        btnCompras=(ImageButton) findViewById(R.id.btnCompras);
        btnVentas=(ImageButton) findViewById(R.id.btnVentas);

        verificarPermisos();
        insert();
        context=this;
        ObtenerSharePreferences();

    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu2, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()){
            case R.id.item1:
                Intent inicio = new Intent(this, menuAjustes.class);
                startActivity(inicio);
                finish();

        }
        return super.onOptionsItemSelected(item);
    }

    public void CambiarAlmacen(View view) {
        Intent cambiar = new Intent(this, Inicio.class);
        startActivity(cambiar);
    }
    public void CambiarCompras(View view) {
        Intent cambiar = new Intent(this, InicioCompras.class);
        startActivity(cambiar);
    }
    public void CambiarVentas(View v){
        Intent i=new Intent(this, InicioVentas.class);
        startActivity(i);
    }
    public void insert() {
        DatabaseOpenHelper dbh = new DatabaseOpenHelper(this, "USUARIOS", null, 1);
        SQLiteDatabase database = dbh.getWritableDatabase();
        ContentValues registro=new ContentValues();
        registro.put("username","admin");
        registro.put("password", "12345678");
        registro.put("permiso_Almacen", 1);
        registro.put("permiso_Ventas", 1);
        registro.put("permiso_Compras", 1);

        database.insert("usuario",null, registro);
        database.close();
       }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void verificarPermisos(){
        int perm=ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE);
        int readperm=ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE);
        int mediaperm=ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_MEDIA_LOCATION);

        if(perm==PackageManager.PERMISSION_GRANTED){

        }else{
            requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},requestcode);
        }
        if(readperm==PackageManager.PERMISSION_GRANTED){

        }else{
            requestPermissions(new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},requestcode);
        }
        if(mediaperm==PackageManager.PERMISSION_GRANTED){

        }else{
            requestPermissions(new String[]{Manifest.permission.ACCESS_MEDIA_LOCATION},requestcode);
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
                        btnAlmacen.setClickable(true);
                    }
                    if (i == 1) {
                        btnCompras.setClickable(true);
                    }
                    if (i == 2) {
                        btnVentas.setClickable(true);
                    }
                }else {
                    if (i == 0) {
                        btnAlmacen.setClickable(false);
                    }
                    if (i == 1) {
                        btnCompras.setClickable(false);
                    }
                    if (i == 2) {
                        btnVentas.setClickable(false);
                    }
                }
            }
        }
    }

    private void ObtenerSharePreferences(){
        SharedPreferences sharedPreferences = this.getSharedPreferences("SESIONADMIN",this.MODE_PRIVATE);
        user=sharedPreferences.getString("username","null");
        if(user.equals("null")){
            new DialogLogin(context, Home.this);
        }
        Operaciones();
    }

    @Override
    public void Resultado(Boolean res, String username) {
        final SharedPreferences sharedPreferences=getSharedPreferences("SESIONADMIN", this.MODE_PRIVATE);
        SharedPreferences.Editor editor=sharedPreferences.edit();
        editor.putString("username",username);
        editor.apply();
        ObtenerSharePreferences();
    }
}