package facemp.edu.br.chamados;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.Date;
import java.util.List;


public class ChamadoRepository {

    private ChamadoDao chamadoDao;
    private LiveData<List<Chamado>> todosChamados;

    public ChamadoRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        chamadoDao = database.chamadoDao();
        todosChamados = chamadoDao.getTodosChamados();
    }

    public void inserir(Chamado chamado) {
        new InserirChamadoAsyncTask(chamadoDao).execute(chamado);
    }

    public void atualizar(Chamado chamado) {
        new AtualizarChamadoAsyncTask(chamadoDao).execute(chamado);
    }

    public void deletar(Chamado chamado) {
        new DeletarChamadoAsyncTask(chamadoDao).execute(chamado);
    }

    public LiveData<List<Chamado>> getTodosChamados() {
        return todosChamados;
    }

    public void getChamadosPorPeriodo(Date dataInicio, Date dataFim, ChamadosCallback callback) {
        new GetChamadosPorPeriodoAsyncTask(chamadoDao, callback).execute(dataInicio, dataFim);
    }

    // Métodos para filtros avançados
    public LiveData<List<Chamado>> getChamadosPorData(Date data) {
        return chamadoDao.getChamadosPorData(data);
    }

    public LiveData<List<Chamado>> getChamadosPendentes() {
        return chamadoDao.getChamadosPendentes();
    }

    public LiveData<List<Chamado>> getChamadosPorDataEStatus(Date data, boolean concluido) {
        return chamadoDao.getChamadosPorDataEStatus(data, concluido);
    }

    public LiveData<List<Chamado>> getChamadosPorPesquisaEStatus(String pesquisa, boolean concluido) {
        return chamadoDao.getChamadosPorPesquisaEStatus(pesquisa, concluido);
    }

    public LiveData<List<Chamado>> getChamadosPorPesquisaEData(String pesquisa, Date data) {
        return chamadoDao.getChamadosPorPesquisaEData(pesquisa, data);
    }

    public LiveData<List<Chamado>> getChamadosPorPesquisaDataEStatus(String pesquisa, Date data, boolean concluido) {
        return chamadoDao.getChamadosPorPesquisaDataEStatus(pesquisa, data, concluido);
    }

    public interface ChamadosCallback {

        void onChamadosCarregados(List<Chamado> chamados);
    }

    private static class GetChamadosPorPeriodoAsyncTask extends AsyncTask<Date, Void, List<Chamado>> {
        private ChamadoDao chamadoDao;
        private ChamadosCallback callback;

        private GetChamadosPorPeriodoAsyncTask(ChamadoDao chamadoDao, ChamadosCallback callback) {
            this.chamadoDao = chamadoDao;
            this.callback = callback;
        }

        @Override
        protected List<Chamado> doInBackground(Date... dates) {
            return chamadoDao.getChamadosPorPeriodo(dates[0], dates[1]);
        }

        @Override
        protected void onPostExecute(List<Chamado> chamados) {
            if (callback != null) {
                callback.onChamadosCarregados(chamados);
            }
        }
    }

    private static class InserirChamadoAsyncTask extends AsyncTask<Chamado, Void, Void> {

        private ChamadoDao chamadoDao;

        private InserirChamadoAsyncTask(ChamadoDao chamadoDao) {
            this.chamadoDao = chamadoDao;
        }

        @Override
        protected Void doInBackground(Chamado... chamados) {
            chamadoDao.inserir(chamados[0]);
            return null;
        }
    }

    private static class AtualizarChamadoAsyncTask extends AsyncTask<Chamado, Void, Void> {
        private ChamadoDao chamadoDao;

        private AtualizarChamadoAsyncTask(ChamadoDao chamadoDao) {
            this.chamadoDao = chamadoDao;
        }

        @Override
        protected Void doInBackground(Chamado... chamados) {
            chamadoDao.atualizar(chamados[0]);
            return null;
        }
    }

    private static class DeletarChamadoAsyncTask extends AsyncTask<Chamado, Void, Void> {
        private ChamadoDao chamadoDao;

        private DeletarChamadoAsyncTask(ChamadoDao chamadoDao) {
            this.chamadoDao = chamadoDao;
        }

        @Override
        protected Void doInBackground(Chamado... chamados) {
            chamadoDao.deletar(chamados[0]);
            return null;
        }
    }
}
