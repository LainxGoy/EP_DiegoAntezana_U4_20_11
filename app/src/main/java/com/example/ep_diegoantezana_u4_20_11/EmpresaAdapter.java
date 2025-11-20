package com.example.ep_diegoantezana_u4_20_11;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ep_diegoantezana_u4_20_11.data.model.Empresa;

import java.util.List;

public class EmpresaAdapter extends RecyclerView.Adapter<EmpresaAdapter.EmpresaViewHolder> {
    private List<Empresa> empresas;
    private MainActivity activity;

    public EmpresaAdapter(List<Empresa> empresas, MainActivity activity) {
        this.empresas = empresas;
        this.activity = activity;
    }

    @NonNull
    @Override
    public EmpresaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_empresa, parent, false);
        return new EmpresaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpresaViewHolder holder, int position) {
        Empresa empresa = empresas.get(position);
        holder.tvNombre.setText(empresa.getNombre());
        holder.tvAbreviatura.setText(empresa.getAbreviatura());
        holder.tvTelefonos.setText(empresa.getTelefonos());
        holder.tvDomicilio.setText(empresa.getDomicilio());

        if (empresa.isPendingSync()) {
            holder.tvEstado.setText("Pendiente sincronización");
            holder.tvEstado.setVisibility(View.VISIBLE);
        } else {
            holder.tvEstado.setVisibility(View.GONE);
        }

        holder.btnEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.editEmpresa(empresa);
            }
        });

        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                activity.deleteEmpresa(empresa);
            }
        });
    }

    @Override
    public int getItemCount() {
        return empresas.size();
    }

    static class EmpresaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre;
        TextView tvAbreviatura;
        TextView tvTelefonos;
        TextView tvDomicilio;
        TextView tvEstado;
        ImageButton btnEdit;
        ImageButton btnDelete;

        public EmpresaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvAbreviatura = itemView.findViewById(R.id.tvAbreviatura);
            tvTelefonos = itemView.findViewById(R.id.tvTelefonos);
            tvDomicilio = itemView.findViewById(R.id.tvDomicilio);
            tvEstado = itemView.findViewById(R.id.tvEstado);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

