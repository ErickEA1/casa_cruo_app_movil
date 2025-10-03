package com.casacru.casacruapp.Dialog;

import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;

import com.casacru.casacruapp.Compras.SolicitudDeCompra;
import com.casacru.casacruapp.Conexion.Conexiones;
import com.casacru.casacruapp.Interfaces.IDocumentos;
import com.casacru.casacruapp.Interfaces.IExistenciaActual;
import com.casacru.casacruapp.Modelo.DtoProductos;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.TareasAsync.TareaDocumentoCSV;
import com.casacru.casacruapp.TareasAsync.TareaDocumentoPDF;
import com.casacru.casacruapp.TareasAsync.TareaSCDocumentoPDF;
import com.casacru.casacruapp.TareasAsync.TareaSolicitudCompra;

import java.sql.Connection;
import java.util.ArrayList;

public class DialogSelectArchivo {

    public interface Finalizo {
        void ResultadoArchivo(Boolean res);

    }
    private DialogSelectArchivo.Finalizo interfaz;
    public DialogSelectArchivo(IDocumentos documentos, Context context, Finalizo actividad, Connection con, ArrayList<DtoProductos> lista) {
        IDocumentos _documento=documentos;
        interfaz = actividad;
        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.activity_dialog_select_archivo);

        RadioButton csvdocument = (RadioButton) dialog.findViewById(R.id.rbcsv);
        RadioButton xlsDocument = (RadioButton) dialog.findViewById(R.id.rbxls);
        RadioButton opcion1 = (RadioButton) dialog.findViewById(R.id.rbsi);
        RadioButton opcion2 = (RadioButton) dialog.findViewById(R.id.rbno);
        Button btnAceptar = (Button) dialog.findViewById(R.id.btnAceptar);

        btnAceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (csvdocument.isChecked()) {
                    new TareaDocumentoCSV(lista,con,context).execute();
                }
                if (xlsDocument.isChecked()) {
                    try {
                        new TareaDocumentoPDF(con,lista,context).execute();
                       // new TareaSCDocumentoPDF(con, lista, context,_documento).execute();
                    }catch (Exception e){
                        Toast.makeText(context,e.getMessage(),Toast.LENGTH_SHORT).show();
                    }
                }
                if(opcion1.isChecked()){
                    interfaz.ResultadoArchivo(true);
                }else if(opcion2.isChecked()){
                    interfaz.ResultadoArchivo(false);
                }
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}