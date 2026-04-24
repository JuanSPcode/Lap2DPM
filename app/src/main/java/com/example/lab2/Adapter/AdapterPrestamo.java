package com.example.lab2.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2.Model.PrestamoConDetalle;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdapterPrestamo extends RecyclerView.Adapter<AdapterPrestamo.PrestamoVH> {

    public List<PrestamoConDetalle> data;
    private final Context context;
    private final boolean esHistorial;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private Runnable onListChanged;

    public AdapterPrestamo(Context context, List<PrestamoConDetalle> data, boolean esHistorial) {
        this.context     = context;
        this.data        = data;
        this.esHistorial = esHistorial;
    }

    public void setOnListChanged(Runnable callback) {
        this.onListChanged = callback;
    }

    @NonNull
    @Override
    public PrestamoVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_prestamo, parent, false);
        return new PrestamoVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PrestamoVH holder, int position) {
        PrestamoConDetalle item = data.get(position);

        holder.tvArticulo.setText(item.nombreArticulo);
        holder.tvPersona.setText(item.nombrePersona + "  " + item.contacto);
        holder.tvFechas.setText(
                "Prestado: " + sdf.format(new Date(item.fechaPrestamo))
                + "   |   Devolver: " + sdf.format(new Date(item.fechaDevolucion)));

        if (esHistorial) {
            holder.btnDevuelto.setVisibility(View.GONE);
            holder.indicador.setBackgroundColor(
                    context.getColor(R.color.md_theme_outlineVariant));
        } else {
            holder.btnDevuelto.setVisibility(View.VISIBLE);
            holder.btnDevuelto.setOnClickListener(v ->
                    new AlertDialog.Builder(context)
                            .setTitle("Marcar como devuelto")
                            .setMessage("¿Confirmas que \"" + item.nombreArticulo
                                    + "\" fue devuelto por " + item.nombrePersona + "?")
                            .setPositiveButton("Confirmar", (dialog, which) -> {
                                executor.execute(() ->
                                        db_prestamo.getInstancia(context)
                                                .prestamoDAO()
                                                .marcarDevuelto(item.idPrestamo));
                                int pos = holder.getAdapterPosition();
                                data.remove(pos);
                                notifyItemRemoved(pos);
                                new AlertDialog.Builder(context)
                                        .setTitle("Préstamo completado")
                                        .setMessage("El préstamo fue marcado como devuelto.")
                                        .setPositiveButton("Aceptar", null)
                                        .show();
                                if (onListChanged != null) onListChanged.run();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show()
            );
        }
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    public static class PrestamoVH extends RecyclerView.ViewHolder {
        public TextView       tvArticulo, tvPersona, tvFechas;
        public MaterialButton btnDevuelto;
        public View           indicador;

        public PrestamoVH(@NonNull View itemView) {
            super(itemView);
            tvArticulo  = itemView.findViewById(R.id.tvArticuloPrestamo);
            tvPersona   = itemView.findViewById(R.id.tvPersonaPrestamo);
            tvFechas    = itemView.findViewById(R.id.tvFechasPrestamo);
            btnDevuelto = itemView.findViewById(R.id.btnMarcarDevuelto);
            indicador   = itemView.findViewById(R.id.indicadorPrestamo);
        }
    }
}
