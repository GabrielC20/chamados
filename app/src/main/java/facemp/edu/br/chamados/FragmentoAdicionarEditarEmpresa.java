package facemp.edu.br.chamados;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

public class FragmentoAdicionarEditarEmpresa extends Fragment {

    private EditText editNomeEmpresa, editCnpj, editEndereco, editTelefone;
    private Button btnSalvar, btnCancelar;
    private EmpresaViewModel viewModel;
    private Empresa empresaAtual;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_edit_company, container, false);

        editNomeEmpresa = view.findViewById(R.id.edit_nome_empresa);
        editCnpj = view.findViewById(R.id.edit_cnpj);
        editEndereco = view.findViewById(R.id.edit_endereco);
        editTelefone = view.findViewById(R.id.edit_telefone);
        btnSalvar = view.findViewById(R.id.btn_salvar);
        btnCancelar = view.findViewById(R.id.btn_cancelar);

        viewModel = new ViewModelProvider(this).get(EmpresaViewModel.class);

        // Verificar se é edição
        if (getArguments() != null && getArguments().containsKey("empresa")) {
            empresaAtual = (Empresa) getArguments().getSerializable("empresa");
            preencherCampos();
        }

        configurarBotoes();

        return view;
    }

    private void preencherCampos() {
        if (empresaAtual != null) {
            editNomeEmpresa.setText(empresaAtual.getNome());
            editCnpj.setText(empresaAtual.getCnpj());
            editEndereco.setText(empresaAtual.getEndereco());
            editTelefone.setText(empresaAtual.getTelefone());
        }
    }

    private void configurarBotoes() {
        btnSalvar.setOnClickListener(v -> salvarEmpresa());
        btnCancelar.setOnClickListener(v -> Navigation.findNavController(requireView()).navigateUp());
    }

    private void salvarEmpresa() {
        String nome = editNomeEmpresa.getText().toString().trim();
        if (nome.isEmpty()) {
            Toast.makeText(getContext(), "Nome da empresa é obrigatório", Toast.LENGTH_SHORT).show();
            return;
        }

        String cnpj = editCnpj.getText().toString().trim();
        String endereco = editEndereco.getText().toString().trim();
        String telefone = editTelefone.getText().toString().trim();

        if (empresaAtual == null) {
            // Nova empresa
            Empresa novaEmpresa = new Empresa(nome, cnpj, endereco, telefone);
            viewModel.inserir(novaEmpresa);
            Toast.makeText(getContext(), "Empresa cadastrada", Toast.LENGTH_SHORT).show();
        } else {
            // Editar empresa
            empresaAtual.setNome(nome);
            empresaAtual.setCnpj(cnpj);
            empresaAtual.setEndereco(endereco);
            empresaAtual.setTelefone(telefone);
            viewModel.atualizar(empresaAtual);
            Toast.makeText(getContext(), "Empresa atualizada", Toast.LENGTH_SHORT).show();
        }

        // Navigate back - will return to company list if we came from there
        Navigation.findNavController(requireView()).navigateUp();

    }
}
