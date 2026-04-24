package com.example.lab2.Adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2.Entitys.Articulo;
import com.example.lab2.Entitys.Categoria;
import com.example.lab2.Model.ArticuloConCategoria;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdapterArticulo extends RecyclerView.Adapter<AdapterArticulo.ArticuloVH> {

    public List<ArticuloConCategoria> data;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Runnable onListChanged;

    public AdapterArticulo(Context context, List<ArticuloConCategoria> data) {
        this.context = context;
        this.data = data;
    }

    public void setOnListChanged(Runnable callback) {
        this.onListChanged = callback;
    }

    @NonNull
    @Override
    public ArticuloVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_articulo, parent, false);
        return new ArticuloVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ArticuloVH holder, int position) {
        ArticuloConCategoria item = data.get(position);

        holder.tvNombre.setText(item.nombreArticulo);
        holder.tvDescripcion.setText(
                (item.descripcion != null && !item.descripcion.isEmpty())
                        ? item.descripcion
                        : "Sin descripción");
        holder.tvCategoria.setText(
                (item.nombreCategoria != null && !item.nombreCategoria.isEmpty())
                        ? item.nombreCategoria
                        : "Sin categoría");

        holder.btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(context)
                        .setTitle("Eliminar artículo")
                        .setMessage("¿Deseas eliminar \"" + item.nombreArticulo + "\"?")
                        .setPositiveButton("Eliminar", (dialog, which) ->
                                executor.execute(() -> {
                                    int prestamosActivos = db_prestamo.getInstancia(context)
                                            .articuloDAO().contarPrestamosActivos(item.idArticulo);

                                    ((android.app.Activity) context).runOnUiThread(() -> {
                                        if (prestamosActivos > 0) {
                                            new AlertDialog.Builder(context)
                                                    .setTitle("No se puede eliminar")
                                                    .setMessage("El artículo \"" + item.nombreArticulo
                                                            + "\" tiene " + prestamosActivos
                                                            + (prestamosActivos == 1
                                                                ? " préstamo registrado."
                                                                : " préstamos registrados.")
                                                            + "\n\nNo es posible eliminar un artículo con préstamos asociados (activos o en historial).")
                                                    .setPositiveButton("Entendido", null)
                                                    .setIcon(android.R.drawable.ic_dialog_alert)
                                                    .show();
                                        } else {
                                            executor.execute(() -> {
                                                db_prestamo db = db_prestamo.getInstancia(context);
                                                Articulo a = db.articuloDAO().obtenerPorId(item.idArticulo);
                                                if (a != null) db.articuloDAO().eliminar(a);
                                            });
                                            int pos = holder.getAdapterPosition();
                                            data.remove(pos);
                                            notifyItemRemoved(pos);
                                            new AlertDialog.Builder(context)
                                                    .setTitle("Artículo eliminado")
                                                    .setMessage("El artículo fue eliminado correctamente.")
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

        holder.btnEditar.setOnClickListener(v -> mostrarDialogoEditar(item, holder));
    }

    private void mostrarDialogoEditar(ArticuloConCategoria item, ArticuloVH holder) {
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_editar_articulo, null);

        TextInputEditText etNombre      = dialogView.findViewById(R.id.etEditNombreArticulo);
        TextInputEditText etDescripcion = dialogView.findViewById(R.id.etEditDescripcionArticulo);
        AutoCompleteTextView spinnerCat = dialogView.findViewById(R.id.spinnerEditCategoriaArticulo);

        etNombre.setText(item.nombreArticulo);
        etDescripcion.setText(item.descripcion);

        executor.execute(() -> {
            List<Categoria> categorias = db_prestamo.getInstancia(context).categoriaDAO().obtenerTodos();
            List<String> nombres = new ArrayList<>();
            nombres.add("Sin categoría");
            for (Categoria c : categorias) nombres.add(c.nombre);

            int seleccionActual = 0;
            for (int i = 0; i < categorias.size(); i++) {
                if (categorias.get(i).idCategoria == (item.idCategoria != null ? item.idCategoria : -1)) {
                    seleccionActual = i + 1;
                    break;
                }
            }
            final int posActual = seleccionActual;
            final List<Categoria> cats = categorias;

            ((android.app.Activity) context).runOnUiThread(() -> {
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        context, android.R.layout.simple_dropdown_item_1line, nombres);
                spinnerCat.setAdapter(adapter);
                spinnerCat.setText(nombres.get(posActual), false);

                new AlertDialog.Builder(context)
                        .setView(dialogView)
                        .setPositiveButton("Guardar", (dialog, which) -> {
                            String nuevoNombre = etNombre.getText() != null
                                    ? etNombre.getText().toString().trim() : "";
                            String nuevaDesc   = etDescripcion.getText() != null
                                    ? etDescripcion.getText().toString().trim() : "";

                            if (nuevoNombre.isEmpty()) {
                                new AlertDialog.Builder(context)
                                        .setTitle("Campo requerido")
                                        .setMessage("El nombre del artículo no puede estar vacío.")
                                        .setPositiveButton("Aceptar", null)
                                        .show();
                                return;
                            }

                            String catSeleccionada = spinnerCat.getText().toString();
                            Integer nuevaIdCategoria = null;
                            String nuevaNombreCat = null;
                            for (Categoria c : cats) {
                                if (c.nombre.equals(catSeleccionada)) {
                                    nuevaIdCategoria = c.idCategoria;
                                    nuevaNombreCat   = c.nombre;
                                    break;
                                }
                            }

                            item.nombreArticulo  = nuevoNombre;
                            item.descripcion     = nuevaDesc;
                            item.idCategoria     = nuevaIdCategoria;
                            item.nombreCategoria = nuevaNombreCat;

                            final Integer finalIdCat = nuevaIdCategoria;
                            executor.execute(() -> {
                                Articulo a = db_prestamo.getInstancia(context)
                                        .articuloDAO().obtenerPorId(item.idArticulo);
                                if (a != null) {
                                    a.nombreArticulo = nuevoNombre;
                                    a.descripcion    = nuevaDesc;
                                    a.idCategoria    = finalIdCat;
                                    db_prestamo.getInstancia(context).articuloDAO().actualizar(a);
                                }
                            });

                            int pos = holder.getAdapterPosition();
                            data.set(pos, item);
                            notifyItemChanged(pos);
                            new AlertDialog.Builder(context)
                                    .setTitle("Artículo actualizado")
                                    .setMessage("Los cambios fueron guardados correctamente.")
                                    .setPositiveButton("Aceptar", null)
                                    .show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            });
        });
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    public static class ArticuloVH extends RecyclerView.ViewHolder {
        public TextView tvNombre, tvDescripcion, tvCategoria;
        public ImageButton btnEditar, btnEliminar;

        public ArticuloVH(@NonNull View itemView) {
            super(itemView);
            tvNombre      = itemView.findViewById(R.id.tvNombreArticulo);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionArticulo);
            tvCategoria   = itemView.findViewById(R.id.chipCategoriaArticulo);
            btnEditar     = itemView.findViewById(R.id.btnEditArticulo);
            btnEliminar   = itemView.findViewById(R.id.btnDeleteArticulo);
        }
    }
}
