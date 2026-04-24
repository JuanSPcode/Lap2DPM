package com.example.lab2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2.Activity.categoriaActivity;
import com.example.lab2.Adapter.AdapterCategoria;
import com.example.lab2.Entitys.Categoria;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CategoriaFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdapterCategoria adapter;
    private List<Categoria> listaCategorias;
    private FloatingActionButton btnAddCategoria;
    private TextView tvEmpty;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public CategoriaFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_categoria, container, false);

        recyclerView    = view.findViewById(R.id.adCategoria);
        btnAddCategoria = view.findViewById(R.id.btnAddCategoria);
        tvEmpty         = view.findViewById(R.id.tvEmptyCategoria);

        listaCategorias = new ArrayList<>();
        adapter = new AdapterCategoria(requireContext(), listaCategorias);
        adapter.setOnListChanged(this::actualizarEstadoVacio);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnAddCategoria.setOnClickListener(v ->
                startActivity(new Intent(requireActivity(), categoriaActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCategorias();
    }

    private void cargarCategorias() {
        executor.execute(() -> {
            List<Categoria> resultado = db_prestamo
                    .getInstancia(requireContext())
                    .categoriaDAO()
                    .obtenerTodos();

            mainHandler.post(() -> {
                listaCategorias.clear();
                listaCategorias.addAll(resultado);
                adapter.notifyDataSetChanged();
                actualizarEstadoVacio();
            });
        });
    }

    private void actualizarEstadoVacio() {
        if (listaCategorias.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}