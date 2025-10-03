package com.casacru.casacruapp.Dialog;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.casacru.casacruapp.Ajustes.CrearUsuario;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;

public class DialogLoginVerificar {

    public interface Finalizo {
        void Resultado(Boolean res);
    }

    private Finalizo interfaz;

    public DialogLoginVerificar(Context context, Finalizo actividad){

        interfaz = actividad;
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.activity_dialog_login_verificacion);

        EditText txtuser=(EditText) dialog.findViewById(R.id.txtuser);
        EditText txtpassword=(EditText) dialog.findViewById(R.id.txtpassword);
        Button btnAceptar = (Button) dialog.findViewById(R.id.btnAceptar);
        Button btnCancelar = (Button) dialog.findViewById(R.id.btnCancelar);
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                interfaz.Resultado(false);
            }
        });
        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean res=false;
                try{
                    if(txtuser.getText().toString() != null && txtpassword.getText().toString() != null) {
                        DatabaseOpenHelper dbh = new DatabaseOpenHelper(context, "USUARIOS", null, 1);
                        SQLiteDatabase database = dbh.getWritableDatabase();
                        Cursor fila = database.rawQuery("select username from usuario where username='admin' and password='" + txtpassword.getText().toString() + "'", null);
                        if (fila.moveToFirst()) {
                            res = true;
                        }
                        database.close();

                        if (res) {
                            interfaz.Resultado(res);
                            Toast.makeText(context, "Se estan eliminando los \n registros anteriores", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        } else {
                            if(txtuser.getText().toString().isEmpty() || !txtuser.getText().toString().equals("admin")){
                                txtuser.setError("Usuario incorrecto");
                            }
                            txtpassword.setError("Contraseña Incorrecta");
                        }
                    }
                }catch (Exception e){
                    String mensaje =e.getMessage();
                     }

            }
        });
        dialog.show();
    }
}
