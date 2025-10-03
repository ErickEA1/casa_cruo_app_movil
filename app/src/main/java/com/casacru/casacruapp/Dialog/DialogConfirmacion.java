package com.casacru.casacruapp.Dialog;

import android.app.Dialog;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import com.casacru.casacruapp.Adaptador.AdaptadorFolios;
import com.casacru.casacruapp.Almacen.ListadoInventario;
import com.casacru.casacruapp.Modelo.ModeloFolios;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;

public class DialogConfirmacion {
    public interface Respuesta
    {
        void resultado(boolean res);
    }
    private Respuesta interfaz;
    public DialogConfirmacion(Context context, Respuesta res ) {
        interfaz=res;

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.activity_dialog_confirmacion);

        TextView txterror=(TextView) dialog.findViewById(R.id.txterror);
        Button btnaceptar=(Button) dialog.findViewById(R.id.btnAceptar);
        Button btnCancelar=(Button) dialog.findViewById(R.id.btnCancelar);
        btnaceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    interfaz.resultado(true);
                    dialog.dismiss();


                }catch (Exception e){
                    String mensage=e.getMessage();
                }
            }
        });
        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                interfaz.resultado(false);
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}
