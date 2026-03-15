package com.ecolim_sac.ecolimapp.Adaptadores;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ecolim_sac.ecolimapp.R;
import com.ecolim_sac.ecolimapp.Modelos.Residuo;

import java.util.ArrayList;

public class ResiduoAdapter extends RecyclerView.Adapter<ResiduoAdapter.ViewHolder> {
    ArrayList<Residuo> lista;

    public ResiduoAdapter(ArrayList<Residuo> lista) { this.lista = lista; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_residuo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Residuo r = lista.get(position);
        holder.t.setText("Tipo: " + r.getTipo());
        holder.p.setText("Peso: " + r.getPeso());
        holder.f.setText("Fecha: " + r.getFecha());
    }

    @Override
    public int getItemCount() { return lista.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView t, p, f;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            t = itemView.findViewById(R.id.txtTipoFila);
            p = itemView.findViewById(R.id.txtPesoFila);
            f = itemView.findViewById(R.id.txtFechaFila);
        }
    }
}