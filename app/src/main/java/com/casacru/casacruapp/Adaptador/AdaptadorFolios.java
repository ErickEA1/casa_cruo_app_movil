package com.casacru.casacruapp.Adaptador;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.ColorSpace;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.casacru.casacruapp.Almacen.ListadoInventario;
import com.casacru.casacruapp.Dialog.DialogConfirmacion;
import com.casacru.casacruapp.Modelo.ModeloFolios;
import com.casacru.casacruapp.Modelo.ModeloPrecios;
import com.casacru.casacruapp.Modelo.ModeloProductos;
import com.casacru.casacruapp.R;
import com.casacru.casacruapp.SQLite.DatabaseOpenHelper;

import java.util.ArrayList;

public class AdaptadorFolios  extends RecyclerView.Adapter<AdaptadorFolios.ViewHolderDatos> implements DialogConfirmacion.Respuesta{
    ArrayList<ModeloFolios> ListDatos;
    Context context;
    private ModeloFolios model;
    private int index;
    final OnItemClickListenerr listenerr;

    @Override
    public void resultado(boolean res) {
        listenerr.onItemClick2(model,res,index);
    }

    public interface OnItemClickListenerr{
        void onItemClick(ModeloFolios item);
        void onItemClick2(ModeloFolios model, boolean res, int index);
    }

    public AdaptadorFolios(ArrayList<ModeloFolios> listDatos, Context context, AdaptadorFolios.OnItemClickListenerr listen) {
        ListDatos = listDatos;
        this.context = context;
        listenerr= (OnItemClickListenerr) listen;
    }

    @NonNull
    @Override
    public ViewHolderDatos onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row_folios,parent,false);
        return new ViewHolderDatos(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolderDatos holder, int position) {
        holder.bindData(ListDatos.get(position),position);
    }

    @Override
    public int getItemCount() {
        return ListDatos.size();
    }

    public class ViewHolderDatos extends RecyclerView.ViewHolder {
        TextView txtFolio,txtAlmacen;
        ImageButton imgDelete;
        public ViewHolderDatos(@NonNull View itemView) {
            super(itemView);

            txtFolio=(TextView) itemView.findViewById(R.id.txtFolio);
            txtAlmacen=(TextView) itemView.findViewById(R.id.txtalmacen);
            imgDelete=(ImageButton) itemView.findViewById(R.id.imgbtnDelete);
        }
        void bindData(final ModeloFolios item, int posicion){
            txtFolio.setText(item.getFolio());
            txtAlmacen.setText(item.getAlmacen());
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    listenerr.onItemClick(item);
                }
            });
            imgDelete.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                   new DialogConfirmacion(context, AdaptadorFolios.this);
                   model=item;
                    index=posicion;

                }
            });
        }
    }
}
