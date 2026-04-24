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

import com.example.lab2.Entitys.Persona;
import com.example.lab2.R;
import com.example.lab2.db_prestamo;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdapterPersona extends RecyclerView.Adapter<AdapterPersona.PersonaVH> {

    public List<Persona> data;
    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private Runnable onListChanged;

    public AdapterPersona(Context context, List<Persona> data) {
        this.context = context;
        this.data    = data;
    }

    public void setOnListChanged(Runnable callback) {
        this.onListChanged = callback;
    }

    @NonNull
    @Override
    public PersonaVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_persona, parent, false);
        return new PersonaVH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonaVH holder, int position) {
        Persona persona = data.get(position);

        holder.tvNombre.setText(persona.nombre);
        holder.tvContacto.setText(persona.contacto);

        holder.btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(context)
                        .setTitle("Eliminar persona")
                        .setMessage("¿Deseas eliminar a \"" + persona.nombre + "\"?")
                        .setPositiveButton("Eliminar", (dialog, which) ->
                                executor.execute(() -> {
                                    int prestamosActivos = db_prestamo.getInstancia(context)
                                            .personaDAO().contarPrestamosActivos(persona.idPersona);

                                    ((android.app.Activity) context).runOnUiThread(() -> {
                                        if (prestamosActivos > 0) {
                                            new AlertDialog.Builder(context)
                                                    .setTitle("No se puede eliminar")
                                                    .setMessage("\"" + persona.nombre
                                                            + "\" tiene " + prestamosActivos
                                                            + (prestamosActivos == 1
                                                                ? " préstamo registrado."
                                                                : " préstamos registrados.")
                                                            + "\n\nNo es posible eliminar una persona con préstamos asociados (activos o en historial).")
                                                    .setPositiveButton("Entendido", null)
                                                    .setIcon(android.R.drawable.ic_dialog_alert)
                                                    .show();
                                        } else {
                                            executor.execute(() ->
                                                    db_prestamo.getInstancia(context).personaDAO().eliminar(persona));
                                            int pos = holder.getAdapterPosition();
                                            data.remove(pos);
                                            notifyItemRemoved(pos);
                                            new AlertDialog.Builder(context)
                                                    .setTitle("Persona eliminada")
                                                    .setMessage("La persona fue eliminada correctamente.")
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

        holder.btnEditar.setOnClickListener(v -> mostrarDialogoEditar(persona, holder));
    }

    private void mostrarDialogoEditar(Persona persona, PersonaVH holder) {
        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_editar_persona, null);

        TextInputEditText etNombre   = dialogView.findViewById(R.id.etEditNombrePersona);
        TextInputEditText etContacto = dialogView.findViewById(R.id.etEditContactoPersona);

        etNombre.setText(persona.nombre);
        etContacto.setText(persona.contacto);

        new AlertDialog.Builder(context)
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevoNombre   = etNombre.getText()   != null ? etNombre.getText().toString().trim()   : "";
                    String nuevoContacto = etContacto.getText() != null ? etContacto.getText().toString().trim() : "";

                    if (nuevoNombre.isEmpty()) {
                        new AlertDialog.Builder(context)
                                .setTitle("Campo requerido")
                                .setMessage("El nombre no puede estar vacío.")
                                .setPositiveButton("Aceptar", null)
                                .show();
                        return;
                    }
                    if (nuevoContacto.isEmpty()) {
                        new AlertDialog.Builder(context)
                                .setTitle("Campo requerido")
                                .setMessage("El número de contacto no puede estar vacío.")
                                .setPositiveButton("Aceptar", null)
                                .show();
                        return;
                    }

                    persona.nombre   = nuevoNombre;
                    persona.contacto = nuevoContacto;

                    executor.execute(() ->
                            db_prestamo.getInstancia(context).personaDAO().actualizar(persona));

                    int pos = holder.getAdapterPosition();
                    data.set(pos, persona);
                    notifyItemChanged(pos);
                    new AlertDialog.Builder(context)
                            .setTitle("Persona actualizada")
                            .setMessage("Los cambios fueron guardados correctamente.")
                            .setPositiveButton("Aceptar", null)
                            .show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    public static class PersonaVH extends RecyclerView.ViewHolder {
        public TextView    tvNombre, tvContacto;
        public ImageButton btnEditar, btnEliminar;

        public PersonaVH(@NonNull View itemView) {
            super(itemView);
            tvNombre    = itemView.findViewById(R.id.tvNombrePersona);
            tvContacto  = itemView.findViewById(R.id.tvContactoPersona);
            btnEditar   = itemView.findViewById(R.id.btnEditPersona);
            btnEliminar = itemView.findViewById(R.id.btnDeletePersona);
        }
    }
}
