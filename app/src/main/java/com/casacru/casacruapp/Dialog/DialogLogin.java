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
import com.casacru.casacruapp.Modelo.ModeloFolios;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;

public class DialogLogin {

    public interface Finalizo {
        void Resultado(Boolean res, String username);
    }

    private Finalizo interfaz;

    public DialogLogin(Context context, Finalizo actividad){

        interfaz = actividad;
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.activity_dialog_login);

        EditText txtuser=(EditText) dialog.findViewById(R.id.txtuser);
        EditText txtpassword=(EditText) dialog.findViewById(R.id.txtpassword);
        Button btnAceptar = (Button) dialog.findViewById(R.id.btnAceptar);
        Button btnSigIn = (Button) dialog.findViewById(R.id.btnSingin);
        btnSigIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Intent i = new Intent(context, CrearUsuario.class);
                    context.startActivity(i);
                }catch (Exception e){
                    String Menssage=e.getMessage();
                }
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
                        Cursor fila = database.rawQuery("select username from usuario where username='" + txtuser.getText().toString() + "' and password='" + txtpassword.getText().toString() + "'", null);
                        if (fila.moveToFirst()) {
                            res = true;
                        }
                        database.close();

                        if (res) {
                            interfaz.Resultado(res, txtuser.getText().toString());
                            dialog.dismiss();
                        } else {
                            if (txtuser.getText().toString().isEmpty()) {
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
