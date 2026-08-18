package facemp.edu.br.chamados;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EmpresaAdapter extends RecyclerView.Adapter<EmpresaAdapter.EmpresaViewHolder> {

    private List<Empresa> empresas;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Empresa empresa);
        void onDeleteClick(Empresa empresa);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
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

        holder.textNome.setText(empresa.getNome());
        holder.textCnpj.setText("CNPJ: " + (empresa.getCnpj() != null ? empresa.getCnpj() : "N/A"));
        holder.textEndereco.setText("Endereço: " + (empresa.getEndereco() != null ? empresa.getEndereco() : "N/A"));
        holder.textTelefone.setText("Telefone: " + (empresa.getTelefone() != null ? empresa.getTelefone() : "N/A"));

        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(empresa);
        });

        holder.btnExcluir.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(empresa);
        });
    }

    @Override
    public int getItemCount() {
        return empresas != null ? empresas.size() : 0;
    }

    public void setEmpresas(List<Empresa> empresas) {
        this.empresas = empresas;
        notifyDataSetChanged();
    }

    static class EmpresaViewHolder extends RecyclerView.ViewHolder {

        TextView textNome, textCnpj, textEndereco, textTelefone;
        Button btnEditar, btnExcluir;

        public EmpresaViewHolder(@NonNull View itemView) {
            super(itemView);

            textNome = itemView.findViewById(R.id.text_nome_empresa);
            textCnpj = itemView.findViewById(R.id.text_cnpj);
            textEndereco = itemView.findViewById(R.id.text_endereco);
            textTelefone = itemView.findViewById(R.id.text_telefone);
            btnEditar = itemView.findViewById(R.id.btn_editar_empresa);
            btnExcluir = itemView.findViewById(R.id.btn_excluir_empresa);
        }
    }
}
