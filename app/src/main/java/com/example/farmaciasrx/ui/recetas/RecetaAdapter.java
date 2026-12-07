package com.example.farmaciasrx.ui.recetas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Receta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecetaAdapter
        extends RecyclerView.Adapter<RecetaAdapter.RecetaViewHolder> {

    public interface OnRecetaActionListener {
        void onVer(Receta receta);
        void onEditar(Receta receta);
        void onEliminar(Receta receta);
    }

    private final List<Receta> lista = new ArrayList<>();
    private final OnRecetaActionListener listener;

    private Map<Integer, String> nombresMedicos;
    private Map<Integer, String> nombresPacientes;

    public RecetaAdapter(OnRecetaActionListener listener) {
        this.listener = listener;
    }

    public void actualizarLista(List<Receta> nuevaLista) {
        lista.clear();

        if (nuevaLista != null) {
            lista.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    public void establecerRelaciones(
            Map<Integer, String> medicos,
            Map<Integer, String> pacientes
    ) {
        nombresMedicos = medicos;
        nombresPacientes = pacientes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecetaViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_receta, parent, false);

        return new RecetaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RecetaViewHolder holder,
            int position
    ) {
        Receta receta = lista.get(position);

        String medico = nombresMedicos == null
                ? "ID " + receta.getIdMedico()
                : nombresMedicos.getOrDefault(
                receta.getIdMedico(),
                "ID " + receta.getIdMedico()
        );

        String paciente = nombresPacientes == null
                ? "ID " + receta.getIdPaciente()
                : nombresPacientes.getOrDefault(
                receta.getIdPaciente(),
                "ID " + receta.getIdPaciente()
        );

        holder.txtId.setText("Receta #" + receta.getIdReceta());
        holder.txtMedicamento.setText(receta.getMedicamento());
        holder.txtFecha.setText("Fecha: " + receta.getFecha());
        holder.txtPaciente.setText("Paciente: " + paciente);
        holder.txtMedico.setText("Médico: " + medico);
        holder.txtCantidad.setText(
                "Cantidad: " + receta.getCantidad() + " " + receta.getUnidad()
        );

        holder.btnVer.setOnClickListener(v -> listener.onVer(receta));
        holder.btnEditar.setOnClickListener(v -> listener.onEditar(receta));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(receta));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class RecetaViewHolder extends RecyclerView.ViewHolder {

        TextView txtId, txtMedicamento, txtFecha;
        TextView txtPaciente, txtMedico, txtCantidad;

        Button btnVer, btnEditar, btnEliminar;

        RecetaViewHolder(@NonNull View itemView) {
            super(itemView);

            txtId = itemView.findViewById(R.id.txtIdReceta);
            txtMedicamento = itemView.findViewById(R.id.txtMedicamento);
            txtFecha = itemView.findViewById(R.id.txtFechaReceta);
            txtPaciente = itemView.findViewById(R.id.txtPacienteReceta);
            txtMedico = itemView.findViewById(R.id.txtMedicoReceta);
            txtCantidad = itemView.findViewById(R.id.txtCantidadReceta);

            btnVer = itemView.findViewById(R.id.btnVerReceta);
            btnEditar = itemView.findViewById(R.id.btnEditarReceta);
            btnEliminar = itemView.findViewById(R.id.btnEliminarReceta);
        }
    }
}
