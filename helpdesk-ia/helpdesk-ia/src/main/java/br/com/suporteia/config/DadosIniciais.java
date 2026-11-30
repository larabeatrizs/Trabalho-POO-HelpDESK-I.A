package br.com.suporteia.config;

import br.com.suporteia.model.*;
import br.com.suporteia.repository.ArtigoRepository;
import br.com.suporteia.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Popula o banco com artigos e tickets de exemplo na primeira execução
 * (sem chamar a IA, para o sistema subir rápido e sem custo).
 */
@Component
public class DadosIniciais implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciais.class);

    private final ArtigoRepository artigos;
    private final TicketRepository tickets;

    public DadosIniciais(ArtigoRepository artigos, TicketRepository tickets) {
        this.artigos = artigos;
        this.tickets = tickets;
    }

    @Override
    public void run(String... args) {
        if (artigos.count() == 0) {
            artigo("Como redefinir minha senha", Categoria.ACESSO_LOGIN, """
                    1. Na tela de login, clique em "Esqueci minha senha".
                    2. Informe o e-mail cadastrado e confirme.
                    3. Você receberá um link válido por 30 minutos (verifique também a caixa de spam).
                    4. Crie uma senha com no mínimo 8 caracteres, incluindo letras e números.
                    Após 5 tentativas erradas a conta fica bloqueada por 15 minutos; o desbloqueio é automático.""");
            artigo("Login com autenticação em dois fatores (2FA) não aceita o código", Categoria.ACESSO_LOGIN, """
                    O código do aplicativo autenticador depende do relógio do celular.
                    1. Ative "data e hora automáticas" no celular.
                    2. Aguarde um novo código e digite-o antes de expirar.
                    3. Se perdeu o celular, use um dos códigos de recuperação gerados na ativação do 2FA.
                    4. Sem códigos de recuperação, o administrador da empresa pode desativar o 2FA em Configurações > Usuários.""");
            artigo("Segunda via de boleto e formas de pagamento", Categoria.FINANCEIRO, """
                    A segunda via fica em Minha Conta > Financeiro > Faturas, botão "Baixar boleto".
                    Boletos vencidos são atualizados automaticamente com multa de 2% e juros de 1% ao mês.
                    Também aceitamos cartão de crédito (recorrente) e Pix. Pagamentos por boleto levam até 2 dias úteis
                    para compensar; por Pix e cartão a liberação é imediata.""");
            artigo("Cobrança em duplicidade", Categoria.FINANCEIRO, """
                    Se identificar duas cobranças da mesma fatura, envie os comprovantes ao suporte.
                    O financeiro confere em até 2 dias úteis e o valor é estornado no mesmo meio de pagamento
                    (cartão: aparece em até 2 faturas; boleto/Pix: depósito em conta informada pelo cliente).""");
            artigo("Erro ao emitir nota fiscal (NF-e) - rejeição da SEFAZ", Categoria.ERRO_SISTEMA, """
                    Rejeições da SEFAZ geralmente indicam dados cadastrais incorretos.
                    1. Abra a nota em Fiscal > Notas emitidas e veja o código de rejeição.
                    2. Código 539/204 (duplicidade): consulte a nota na SEFAZ antes de reenviar.
                    3. Código 225/215 (schema): verifique NCM, CFOP e CEST dos produtos.
                    4. Certificado digital vencido gera rejeição 280: renove e instale em Configurações > Certificado.""");
            artigo("Relatórios lentos ou que não carregam", Categoria.ERRO_SISTEMA, """
                    Relatórios com períodos muito longos podem demorar. Recomendações:
                    1. Filtre por no máximo 12 meses.
                    2. Use a opção "Gerar em segundo plano"; o arquivo chega por e-mail.
                    3. Limpe o cache do navegador ou teste em janela anônima.
                    Se persistir, informe o nome do relatório, filtros usados e horário da tentativa.""");
            artigo("Como cadastrar um novo usuário na empresa", Categoria.DUVIDA_USO, """
                    Somente administradores podem cadastrar usuários.
                    1. Acesse Configurações > Usuários > Novo usuário.
                    2. Informe nome, e-mail e o perfil de acesso (Administrador, Financeiro, Vendas ou Estoque).
                    3. O usuário recebe um convite por e-mail para criar a senha.
                    O número de usuários depende do plano contratado.""");
            artigo("Como exportar dados para Excel", Categoria.DUVIDA_USO, """
                    Todas as listagens têm o botão "Exportar" no canto superior direito.
                    Escolha o formato XLSX ou CSV. Os filtros aplicados na tela são respeitados na exportação.""");
            log.info("Base de conhecimento de exemplo criada.");
        }

        if (tickets.count() == 0) {
            ticket("Não consigo entrar no sistema", "Mariana Souza", "mariana@lojasol.com.br",
                    "Desde hoje cedo o sistema diz que minha senha está errada. Já tentei várias vezes e agora apareceu que a conta está bloqueada. Preciso fechar o caixa!",
                    Categoria.ACESSO_LOGIN, Prioridade.ALTA, Sentimento.NEGATIVO, Status.ABERTO,
                    "Usuária com conta bloqueada após várias tentativas de senha; precisa acessar para fechar o caixa.",
                    "senha, bloqueio, login");
            ticket("Fui cobrado duas vezes este mês", "Carlos Lima", "carlos@padariapao.com",
                    "Absurdo! Vieram duas cobranças de R$ 289,90 no meu cartão referentes a novembro. Quero meu dinheiro de volta imediatamente.",
                    Categoria.FINANCEIRO, Prioridade.ALTA, Sentimento.MUITO_NEGATIVO, Status.EM_ANDAMENTO,
                    "Cliente relata cobrança duplicada de R$ 289,90 no cartão em novembro e pede estorno.",
                    "cobrança, duplicidade, estorno, cartão");
            ticket("NF-e rejeitada com erro 280", "Fernanda Alves", "fiscal@distribuidoranorte.com",
                    "Nenhuma nota fiscal está saindo desde ontem, todas voltam com rejeição 280. Temos 40 pedidos parados aguardando faturamento.",
                    Categoria.ERRO_SISTEMA, Prioridade.CRITICA, Sentimento.NEGATIVO, Status.ABERTO,
                    "Todas as NF-e estão sendo rejeitadas (280), bloqueando o faturamento de 40 pedidos.",
                    "nf-e, sefaz, rejeição 280, certificado");
            ticket("Como adiciono um vendedor novo?", "Roberto Dias", "roberto@autopecasrd.com",
                    "Bom dia! Contratamos um vendedor e gostaria de saber como dar acesso a ele no sistema. Obrigado!",
                    Categoria.DUVIDA_USO, Prioridade.BAIXA, Sentimento.POSITIVO, Status.ABERTO,
                    "Cliente quer saber como cadastrar um novo usuário com perfil de vendedor.",
                    "usuário, cadastro, permissões");
            ticket("Sugestão: modo escuro", "Juliana Prado", "juliana@studiojp.com",
                    "Uso o sistema o dia inteiro e seria ótimo ter um tema escuro para cansar menos a vista.",
                    Categoria.SUGESTAO, Prioridade.BAIXA, Sentimento.POSITIVO, Status.RESOLVIDO,
                    "Sugestão de implementar tema escuro na interface.",
                    "interface, tema escuro");
            log.info("Tickets de exemplo criados.");
        }
    }

    private void artigo(String titulo, Categoria categoria, String conteudo) {
        Artigo a = new Artigo();
        a.setTitulo(titulo);
        a.setCategoria(categoria);
        a.setConteudo(conteudo);
        artigos.save(a);
    }

    private void ticket(String titulo, String cliente, String email, String descricao,
                        Categoria categoria, Prioridade prioridade, Sentimento sentimento, Status status,
                        String resumo, String tags) {
        Ticket t = new Ticket();
        t.setTitulo(titulo);
        t.setCliente(cliente);
        t.setEmail(email);
        t.setDescricao(descricao);
        t.setCategoria(categoria);
        t.setPrioridade(prioridade);
        t.setSentimento(sentimento);
        t.setStatus(status);
        t.setResumoIa(resumo);
        t.setTags(tags);
        t.setTriadoPorIa(true);
        tickets.save(t);
    }
}
