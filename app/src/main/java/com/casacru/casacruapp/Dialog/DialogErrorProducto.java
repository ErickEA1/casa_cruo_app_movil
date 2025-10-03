package com.casacru.casacruapp.Dialog;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import com.casacru.casacruapp.R;

public class DialogErrorProducto {

    public DialogErrorProducto(Context context) {

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.setContentView(R.layout.activity_dialog_error_producto);

        TextView txterror=(TextView) dialog.findViewById(R.id.txterror);
        Button btnaceptar=(Button) dialog.findViewById(R.id.btnAceptar);
        txterror.setText("El producto no existe o el codigo de barras es diferente");
        btnaceptar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });
        dialog.show();
    }
    }