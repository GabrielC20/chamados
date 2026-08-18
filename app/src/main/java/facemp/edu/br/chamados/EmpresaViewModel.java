package facemp.edu.br.chamados;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class EmpresaViewModel extends AndroidViewModel {

    private EmpresaRepository repository;
    private LiveData<List<Empresa>> todasEmpresas;

    public EmpresaViewModel(@NonNull Application application) {
        super(application);
        repository = new EmpresaRepository(application);
        todasEmpresas = repository.getTodasEmpresas();
    }

    public void inserir(Empresa empresa) {
        repository.inserir(empresa);
    }

    public void atualizar(Empresa empresa) {
        repository.atualizar(empresa);
    }

    public void deletar(Empresa empresa) {
        repository.deletar(empresa);
    }

    public LiveData<List<Empresa>> getTodasEmpresas() {
        return todasEmpresas;
    }

    public List<Empresa> getTodasEmpresasSync() {
        return repository.getTodasEmpresasSync();
    }

    public LiveData<List<Empresa>> buscarEmpresas(String query) {
        return repository.buscarEmpresas(query);
    }
}
