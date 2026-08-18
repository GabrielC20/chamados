package facemp.edu.br.chamados;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EmpresaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void inserir(Empresa empresa);

    @Update
    void atualizar(Empresa empresa);

    @Delete
    void deletar(Empresa empresa);

    @Query("SELECT * FROM empresas ORDER BY nome ASC")
    LiveData<List<Empresa>> getTodasEmpresas();

    @Query("SELECT * FROM empresas ORDER BY nome ASC")
    List<Empresa> getTodasEmpresasSync();

    @Query("SELECT * FROM empresas WHERE id = :id")
    Empresa getEmpresaById(int id);

    @Query("SELECT * FROM empresas WHERE nome LIKE '%' || :query || '%' OR cnpj LIKE '%' || :query || '%'")
    LiveData<List<Empresa>> buscarEmpresas(String query);
}
