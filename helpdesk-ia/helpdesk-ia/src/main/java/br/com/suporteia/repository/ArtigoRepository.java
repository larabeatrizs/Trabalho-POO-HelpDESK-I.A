package br.com.suporteia.repository;

import br.com.suporteia.model.Artigo;
import br.com.suporteia.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ArtigoRepository extends JpaRepository<Artigo, Long> {

    List<Artigo> findByCategoriaOrderByCriadoEmDesc(Categoria categoria);

    List<Artigo> findAllByOrderByCriadoEmDesc();

    @Query("""
           select a from Artigo a
           where lower(a.titulo) like lower(concat('%', :termo, '%'))
              or lower(a.conteudo) like lower(concat('%', :termo, '%'))
           """)
    List<Artigo> buscarPorTermo(@Param("termo") String termo);
}
