package com.example.proyecto_2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.EquipoViewHolder> {

    private List<EquipoModel> equipos;
    private OnEditClickListener onEditClickListener;

    public interface OnEditClickListener {
        void onEditClick(EquipoModel equipo);
    }

    public EquipoAdapter(List<EquipoModel> equipos) {
        this.equipos = equipos;
    }

    public void setOnEditClickListener(OnEditClickListener listener) {
        this.onEditClickListener = listener;
    }

    @NonNull
    @Override
    public EquipoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipo, parent, false);
        return new EquipoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipoViewHolder holder, int position) {
        EquipoModel equipo = equipos.get(position);
        holder.tvNombreEquipo.setText(equipo.getNombre());
        holder.tvDisponible.setText(equipo.isDisponible() ? "Disponible" : "No disponible");
        holder.tvDisponible.setTextColor(equipo.isDisponible() ?
            holder.itemView.getContext().getColor(R.color.green_dark) :
            holder.itemView.getContext().getColor(R.color.gray_dark));

        holder.btnEditar.setOnClickListener(v -> {
            if (onEditClickListener != null) {
                onEditClickListener.onEditClick(equipo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return equipos.size();
    }

    public static class EquipoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombreEquipo, tvDisponible;
        ImageButton btnEditar;

        public EquipoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreEquipo = itemView.findViewById(R.id.tvNombreEquipo);
            tvDisponible = itemView.findViewById(R.id.tvDisponible);
            btnEditar = itemView.findViewById(R.id.btnEditar);
        }
    }
}
