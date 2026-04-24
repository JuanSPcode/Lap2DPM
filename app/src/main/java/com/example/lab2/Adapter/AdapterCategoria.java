package com.example.lab2.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2.Entitys.Categoria;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdapterCategoria extends RecyclerView.Adapter<AdapterCategoria.CategoriaVH> {

    public List<Categoria> dataCategoria;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Runnable onListChanged;

    public AdapterCategoria(Context context, List<Categoria> dataCategoria) {
        this.context       = context;
        this.dataCategoria = dataCategoria;
    }

    public void setOnListChanged(Runnable callback) {
        this.onListChanged = callback;
    }

    @NonNull
    @Override
    public CategoriaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_categoria, parent, false);
        return new CategoriaVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoriaVH holder, int position) {
        Categoria categoria = dataCategoria.get(position);
        holder.txtNombre.setText(categoria.nombre);

        holder.btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(context)
                        .setTitle("Eliminar categoría")
                        .setMessage("¿Deseas eliminar \"" + categoria.nombre + "\"?")
                        .setPositiveButton("Eliminar", (dialog, which) ->
                                executor.execute(() -> {
                                    int articulosAsociados = db_prestamo.getInstancia(context)
                                            .categoriaDAO()
                                            .contarArticulosAsociados(categoria.idCategoria);

                                    ((android.app.Activity) context).runOnUiThread(() -> {
                                        if (articulosAsociados > 0) {
                                            new AlertDialog.Builder(context)
                                                    .setTitle("No se puede eliminar")
                                                    .setMessage("La categoría \"" + categoria.nombre
                                                            + "\" está asociada a " + articulosAsociados
                                                            + (articulosAsociados == 1 ? " artículo." : " artículos.")
                                                            + "\n\nReasigna o elimina esos artículos primero.")
                                                    .setPositiveButton("Entendido", null)
                                                    .setIcon(android.R.drawable.ic_dialog_alert)
                                                    .show();
                                        } else {
                                            executor.execute(() ->
                                                    db_prestamo.getInstancia(context)
                                                            .categoriaDAO().eliminar(categoria));
                                            int pos = holder.getAdapterPosition();
                                            dataCategoria.remove(pos);
                                            notifyItemRemoved(pos);
                                            new AlertDialog.Builder(context)
                                                    .setTitle("Categoría eliminada")
                                                    .setMessage("La categoría fue eliminada correctamente.")
                                                    .setPositiveButton("Aceptar", null)
                                                    .show();
                                            if (onListChanged != null) onListChanged.run();
                                        }
                                    });
                                })
                        )
                        .setNegativeButton("Cancelar", null)
                        .show()
        );

        holder.btnEditar.setOnClickListener(v -> {
            View dialogView = LayoutInflater.from(context)
                    .inflate(R.layout.dialog_editar_categoria, null);
            TextInputEditText etNombre = dialogView.findViewById(R.id.etEditCategoria);
            etNombre.setText(categoria.nombre);

            new AlertDialog.Builder(context)
                    .setView(dialogView)
                    .setPositiveButton("Guardar", (dialog, which) -> {
                        String nuevoNombre = etNombre.getText() != null
                                ? etNombre.getText().toString().trim() : "";
                        if (nuevoNombre.isEmpty()) {
                            new AlertDialog.Builder(context)
                                    .setTitle("Campo requerido")
                                    .setMessage("El nombre de la categoría no puede estar vacío.")
                                    .setPositiveButton("Aceptar", null)
                                    .show();
                            return;
                        }
                        categoria.nombre = nuevoNombre;
                        executor.execute(() ->
                                db_prestamo.getInstancia(context).categoriaDAO().actualizar(categoria));
                        int pos = holder.getAdapterPosition();
                        dataCategoria.set(pos, categoria);
                        notifyItemChanged(pos);
                        new AlertDialog.Builder(context)
                                .setTitle("Categoría actualizada")
                                .setMessage("Los cambios fueron guardados correctamente.")
                                .setPositiveButton("Aceptar", null)
                                .show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return dataCategoria == null ? 0 : dataCategoria.size();
    }

    public static class CategoriaVH extends RecyclerView.ViewHolder {
        public TextView    txtNombre;
        public ImageButton btnEditar, btnEliminar;

        public CategoriaVH(@NonNull View itemView) {
            super(itemView);
            txtNombre   = itemView.findViewById(R.id.categoria);
            btnEditar   = itemView.findViewById(R.id.btnEditCategoria);
            btnEliminar = itemView.findViewById(R.id.btnDeleteCategoria);
        }
    }
}
