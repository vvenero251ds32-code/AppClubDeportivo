package com.club.deportivo.ui.inscripcion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.club.deportivo.databinding.ItemInscripcionEquipoBinding;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

public class InscripcionAdapter extends RecyclerView.Adapter<InscripcionAdapter.ViewHolder> {

    public interface OnDesinscribirClickListener {
        void onDesinscribirClick(InscripcionEquipo ie);
    }

    private final List<InscripcionEquipo> items = new ArrayList<>();
    private final OnDesinscribirClickListener desinscribirListener;
    private final boolean puedeDesinscribir;

    public InscripcionAdapter(OnDesinscribirClickListener desinscribirListener, boolean puedeDesinscribir) {
        this.desinscribirListener = desinscribirListener;
        this.puedeDesinscribir = puedeDesinscribir;
    }

    public void setLista(List<InscripcionEquipo> nuevas) {
        items.clear();
        if (nuevas != null) items.addAll(nuevas);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInscripcionEquipoBinding b = ItemInscripcionEquipoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InscripcionEquipo ie = items.get(position);
        holder.b.tvNombreEquipo.setText(ie.equipoNombre);

        String delegado = ie.nombreDelegado != null ? ie.nombreDelegado : ie.dniDelegado;
        holder.b.tvDelegadoInfo.setText("Delegado: " + (delegado != null ? delegado : "S/D"));

        String fecha = ie.fechaInscripcion != null ? ie.fechaInscripcion : "";
        holder.b.tvFechaInscripcion.setText("Inscrito el: " + fecha);

        if (puedeDesinscribir) {
            holder.b.ibDesinscribir.setVisibility(View.VISIBLE);
            holder.b.ibDesinscribir.setOnClickListener(v -> {
                if (desinscribirListener != null) desinscribirListener.onDesinscribirClick(ie);
            });
        } else {
            holder.b.ibDesinscribir.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemInscripcionEquipoBinding b;

        ViewHolder(ItemInscripcionEquipoBinding b) {
            super(b.getRoot());
            this.b = b;
        }
    }
}
