package com.example.cultivos_orquideas;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador para mostrar los reportes de cultivos de orquídeas en un RecyclerView con CardView.
 */
public class ReporteAdapter extends RecyclerView.Adapter<ReporteAdapter.ReporteViewHolder> {
    public static class ItemReporte {
        public final String nombre;
        public final String especie;
        public final String estado;

        public ItemReporte(String nombre, String especie, String estado) {
            this.nombre = nombre;
            this.especie = especie;
            this.estado = estado;
        }
    }
    private final List<ItemReporte> listaReportes = new ArrayList<>();

    public void actualizarDatos(List<ItemReporte> nuevosDatos) {
        listaReportes.clear();
        if (nuevosDatos != null) {
            listaReportes.addAll(nuevosDatos);
        }
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public ReporteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reporte, parent, false);
        return new ReporteViewHolder(vista);
    }
    @Override
    public void onBindViewHolder(@NonNull ReporteViewHolder holder, int position) {
        ItemReporte item = listaReportes.get(position);
        holder.tvNombre.setText(item.nombre);
        holder.tvEspecie.setText("Especie: " + item.especie);
        holder.tvEstado.setText("Estado: " + item.estado);
    }
    @Override
    public int getItemCount() {
        return listaReportes.size();
    }
    static class ReporteViewHolder extends RecyclerView.ViewHolder {
        final TextView tvNombre;
        final TextView tvEspecie;
        final TextView tvEstado;
        ReporteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombrePlanta);
            tvEspecie = itemView.findViewById(R.id.tvEspeciePlanta);
            tvEstado = itemView.findViewById(R.id.tvEstadoPlanta);
        }
    }
}