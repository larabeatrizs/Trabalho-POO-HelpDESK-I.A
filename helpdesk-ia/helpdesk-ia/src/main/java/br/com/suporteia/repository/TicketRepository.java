package br.com.suporteia.repository;

import br.com.suporteia.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("""
           select t from Ticket t
           where (:status is null or t.status = :status)
             and (:prioridade is null or t.prioridade = :prioridade)
             and (:categoria is null or t.categoria = :categoria)
           order by t.criadoEm desc
           """)
    List<Ticket> filtrar(@Param("status") Status status,
                         @Param("prioridade") Prioridade prioridade,
                         @Param("categoria") Categoria categoria);

    long countByStatus(Status status);

    long countByPrioridade(Prioridade prioridade);

    long countByCategoria(Categoria categoria);

    long countBySentimento(Sentimento sentimento);

    List<Ticket> findTop10ByOrderByCriadoEmDesc();

    List<Ticket> findTop20ByStatusInOrderByCriadoEmDesc(List<Status> status);

    @Query("""
           select t from Ticket t
           where lower(t.titulo) like lower(concat('%', :termo, '%'))
              or lower(t.descricao) like lower(concat('%', :termo, '%'))
           order by t.criadoEm desc
           """)
    List<Ticket> buscarPorTermo(@Param("termo") String termo);
}
