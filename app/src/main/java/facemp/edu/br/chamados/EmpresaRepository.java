package facemp.edu.br.chamados;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.List;

public class EmpresaRepository {

    private EmpresaDao empresaDao;
    private LiveData<List<Empresa>> todasEmpresas;

    public EmpresaRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        empresaDao = database.empresaDao();
        todasEmpresas = empresaDao.getTodasEmpresas();
    }

    public void inserir(Empresa empresa) {
        new InserirEmpresaAsyncTask(empresaDao).execute(empresa);
    }

    public void atualizar(Empresa empresa) {
        new AtualizarEmpresaAsyncTask(empresaDao).execute(empresa);
    }

    public void deletar(Empresa empresa) {
        new DeletarEmpresaAsyncTask(empresaDao).execute(empresa);
    }

    public LiveData<List<Empresa>> getTodasEmpresas() {
        return todasEmpresas;
    }

    public List<Empresa> getTodasEmpresasSync() {
        return empresaDao.getTodasEmpresasSync();
    }

    public LiveData<List<Empresa>> buscarEmpresas(String query) {
        return empresaDao.buscarEmpresas(query);
    }

    private static class InserirEmpresaAsyncTask extends AsyncTask<Empresa, Void, Void> {
        private EmpresaDao empresaDao;

        private InserirEmpresaAsyncTask(EmpresaDao empresaDao) {
            this.empresaDao = empresaDao;
        }

        @Override
        protected Void doInBackground(Empresa... empresas) {
            empresaDao.inserir(empresas[0]);
            return null;
        }
    }

    private static class AtualizarEmpresaAsyncTask extends AsyncTask<Empresa, Void, Void> {
        private EmpresaDao empresaDao;

        private AtualizarEmpresaAsyncTask(EmpresaDao empresaDao) {
            this.empresaDao = empresaDao;
        }

        @Override
        protected Void doInBackground(Empresa... empresas) {
            empresaDao.atualizar(empresas[0]);
            return null;
        }
    }

    private static class DeletarEmpresaAsyncTask extends AsyncTask<Empresa, Void, Void> {
        private EmpresaDao empresaDao;

        private DeletarEmpresaAsyncTask(EmpresaDao empresaDao) {
            this.empresaDao = empresaDao;
        }

        @Override
        protected Void doInBackground(Empresa... empresas) {
            empresaDao.deletar(empresas[0]);
            return null;
        }
    }
}
