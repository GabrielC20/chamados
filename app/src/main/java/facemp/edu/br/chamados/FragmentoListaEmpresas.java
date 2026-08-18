package facemp.edu.br.chamados;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

public class FragmentoListaEmpresas extends Fragment {

    private EmpresaViewModel empresaViewModel;
    private EmpresaAdapter empresaAdapter;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmpty;
    private FloatingActionButton fabAdicionar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_company_list, container, false);

        recyclerView = view.findViewById(R.id.recycler_empresas);
        layoutEmpty = view.findViewById(R.id.layout_empty);
        fabAdicionar = view.findViewById(R.id.fab_adicionar_empresa);

        // Setup RecyclerView
        empresaAdapter = new EmpresaAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(empresaAdapter);

        // Setup ViewModel
        empresaViewModel = new ViewModelProvider(this).get(EmpresaViewModel.class);
        empresaViewModel.getTodasEmpresas().observe(getViewLifecycleOwner(), empresas -> {
            empresaAdapter.setEmpresas(empresas);
            
            // Show empty state if no companies
            if (empresas == null || empresas.isEmpty()) {
                layoutEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                layoutEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });

        // Setup click listeners
        empresaAdapter.setOnItemClickListener(new EmpresaAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Empresa empresa) {
                // Navigate to edit company fragment
                Bundle bundle = new Bundle();
                bundle.putSerializable("empresa", empresa);
                Navigation.findNavController(view).navigate(R.id.action_lista_empresas_to_edit_empresa, bundle);
            }

            @Override
            public void onDeleteClick(Empresa empresa) {
                // Show confirmation dialog
                new AlertDialog.Builder(getContext())
                        .setTitle("Confirmar Exclusão")
                        .setMessage("Deseja realmente excluir a empresa \"" + empresa.getNome() + "\"?")
                        .setPositiveButton("Excluir", (dialog, which) -> {
                            empresaViewModel.deletar(empresa);
                            Snackbar.make(view, "Empresa excluída com sucesso!", Snackbar.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        // FAB click to add new company
        fabAdicionar.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.action_lista_empresas_to_add_empresa);
        });

        return view;
    }
}
