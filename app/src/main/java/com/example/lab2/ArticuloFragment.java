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

import com.example.lab2.Activity.ArticuloActivity;
import com.example.lab2.Adapter.AdapterArticulo;
import com.example.lab2.Model.ArticuloConCategoria;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ArticuloFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdapterArticulo adapter;
    private List<ArticuloConCategoria> listaArticulos;
    private FloatingActionButton btnAddArticulo;
    private TextView tvEmpty;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler      = new Handler(Looper.getMainLooper());

    public ArticuloFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_articulo, container, false);

        recyclerView   = view.findViewById(R.id.rvArticulos);
        btnAddArticulo = view.findViewById(R.id.btnAddArticulo);
        tvEmpty        = view.findViewById(R.id.tvEmptyArticulo);

        listaArticulos = new ArrayList<>();
        adapter = new AdapterArticulo(requireContext(), listaArticulos);
        adapter.setOnListChanged(this::actualizarEstadoVacio);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnAddArticulo.setOnClickListener(v ->
                startActivity(new Intent(requireActivity(), ArticuloActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarArticulos();
    }

    private void cargarArticulos() {
        executor.execute(() -> {
            List<ArticuloConCategoria> resultado = db_prestamo
                    .getInstancia(requireContext())
                    .articuloDAO()
                    .obtenerTodosConCategoria();

            mainHandler.post(() -> {
                listaArticulos.clear();
                listaArticulos.addAll(resultado);
                adapter.notifyDataSetChanged();
                actualizarEstadoVacio();
            });
        });
    }

    private void actualizarEstadoVacio() {
        if (listaArticulos.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}