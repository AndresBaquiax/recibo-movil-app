package com.example.proyecto_2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class SolicitudAdapter extends RecyclerView.Adapter<SolicitudAdapter.SolicitudViewHolder> {

    private final List<SolicitudModel> solicitudes;

    public SolicitudAdapter(List<SolicitudModel> solicitudes) {
        this.solicitudes = solicitudes;
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_solicitud, parent, false);
        return new SolicitudViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        SolicitudModel solicitud = solicitudes.get(position);

        holder.tvCurso.setText(solicitud.getCurso());
        holder.tvCarrera.setText(solicitud.getCarrera());
        holder.tvAula.setText(solicitud.getAula());
        holder.tvCelular.setText(solicitud.getCelular());

        String horaDe = solicitud.getHoraDe().substring(11, 16);
        String horaAsta = solicitud.getHoraAsta().substring(11, 16);
        holder.tvHorario.setText(String.format("%s - %s", horaDe, horaAsta));

        holder.tvUsuario.setText(solicitud.getUsuario().getNombre());

        if (solicitud.getEquipos() == null || solicitud.getEquipos().isEmpty()) {
            holder.tvEquipos.setText("Ninguno");
        } else {
            StringBuilder equipos = new StringBuilder();
            for (int i = 0; i < solicitud.getEquipos().size(); i++) {
                equipos.append(solicitud.getEquipos().get(i).getNombre());
                if (i < solicitud.getEquipos().size() - 1) {
                    equipos.append(", ");
                }
            }
            holder.tvEquipos.setText(equipos.toString());
        }

        holder.tvObservaciones.setText(solicitud.getObservaciones());
    }

    @Override
    public int getItemCount() {
        return solicitudes.size();
    }

    public static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        TextView tvCurso, tvCarrera, tvAula, tvCelular, tvHorario, tvUsuario, tvEquipos, tvObservaciones;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCurso = itemView.findViewById(R.id.tvCurso);
            tvCarrera = itemView.findViewById(R.id.tvCarrera);
            tvAula = itemView.findViewById(R.id.tvAula);
            tvCelular = itemView.findViewById(R.id.tvCelular);
            tvHorario = itemView.findViewById(R.id.tvHorario);
            tvUsuario = itemView.findViewById(R.id.tvUsuario);
            tvEquipos = itemView.findViewById(R.id.tvEquipos);
            tvObservaciones = itemView.findViewById(R.id.tvObservaciones);
        }
    }
}
