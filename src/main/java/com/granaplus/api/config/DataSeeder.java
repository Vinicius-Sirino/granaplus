package com.granaplus.api.config;

import com.granaplus.api.model.Categoria;
import com.granaplus.api.model.FormaPagamento;
import com.granaplus.api.model.Meta;
import com.granaplus.api.model.StatusTransacao;
import com.granaplus.api.model.TipoTransacao;
import com.granaplus.api.model.Transacao;
import com.granaplus.api.model.Usuario;
import com.granaplus.api.repository.CategoriaRepository;
import com.granaplus.api.repository.MetaRepository;
import com.granaplus.api.repository.TransacaoRepository;
import com.granaplus.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private static final String SENHA_USUARIO_TESTE = "senha123";

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final TransacaoRepository transacaoRepository;
    private final MetaRepository metaRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${granaplus.usuario-teste.email:teste@granaplus.com}")
    private String emailUsuarioTeste;

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.existsByEmail(emailUsuarioTeste)) {
            log.info("Seed ignorado: usuario {} ja existe.", emailUsuarioTeste);
            return;
        }

        Usuario usuario = usuarioRepository.save(Usuario.builder()
                .nomeCompleto("Usuario Teste")
                .email(emailUsuarioTeste)
                .senha(passwordEncoder.encode(SENHA_USUARIO_TESTE))
                .build());

        Categoria alimentacao = salvarCategoria("Alimentação", TipoTransacao.DESPESA, "#FF6B6B",
                "Mercado, restaurantes e delivery", usuario);
        Categoria moradia = salvarCategoria("Moradia", TipoTransacao.DESPESA, "#4D96FF",
                "Aluguel, condominio e contas de casa", usuario);
        Categoria transporte = salvarCategoria("Transporte", TipoTransacao.DESPESA, "#FFB84C",
                "Combustivel, transporte publico e aplicativos", usuario);
        Categoria lazer = salvarCategoria("Lazer", TipoTransacao.DESPESA, "#9B5DE5",
                "Cinema, viagens e entretenimento", usuario);
        Categoria assinaturas = salvarCategoria("Assinaturas", TipoTransacao.DESPESA, "#00BBF9",
                "Servicos recorrentes e streaming", usuario);
        Categoria salario = salvarCategoria("Salário", TipoTransacao.RECEITA, "#2ECC71",
                "Salario e outras receitas recorrentes", usuario);

        YearMonth mesAtual = YearMonth.now();
        List<Transacao> transacoes = List.of(
                criarTransacao(mesAtual, 5, "5500.00", TipoTransacao.RECEITA, salario,
                        FormaPagamento.PIX, StatusTransacao.PAGO, "Salário mensal",
                        "Pagamento referente ao mes atual", usuario),
                criarTransacao(mesAtual, 7, "320.45", TipoTransacao.DESPESA, alimentacao,
                        FormaPagamento.CARTAO, StatusTransacao.PAGO, "Supermercado do mes",
                        null, usuario),
                criarTransacao(mesAtual, 10, "1500.00", TipoTransacao.DESPESA, moradia,
                        FormaPagamento.PIX, StatusTransacao.PAGO, "Aluguel",
                        "Vencimento no dia 10", usuario),
                criarTransacao(mesAtual, 12, "180.00", TipoTransacao.DESPESA, transporte,
                        FormaPagamento.DINHEIRO, StatusTransacao.PAGO, "Combustível",
                        null, usuario),
                criarTransacao(mesAtual, 15, "120.00", TipoTransacao.DESPESA, lazer,
                        FormaPagamento.CARTAO, StatusTransacao.PAGO, "Cinema e jantar",
                        null, usuario),
                criarTransacao(mesAtual, 20, "39.90", TipoTransacao.DESPESA, assinaturas,
                        FormaPagamento.CARTAO, StatusTransacao.PENDENTE, "Streaming",
                        "Cobranca prevista para o dia 20", usuario)
        );
        transacaoRepository.saveAll(transacoes);

        metaRepository.save(Meta.builder()
                .nome("Reserva de Emergência")
                .valorAlvo(new BigDecimal("10000.00"))
                .valorAtual(new BigDecimal("3500.00"))
                .prazo(LocalDate.now().plusMonths(6))
                .usuario(usuario)
                .build());

        log.info("Seed concluido. Usuario de teste: {} | senha: {}", emailUsuarioTeste, SENHA_USUARIO_TESTE);
    }

    private Categoria salvarCategoria(
            String nome,
            TipoTransacao tipo,
            String cor,
            String descricao,
            Usuario usuario
    ) {
        return categoriaRepository.save(Categoria.builder()
                .nome(nome)
                .tipo(tipo)
                .cor(cor)
                .descricao(descricao)
                .usuario(usuario)
                .build());
    }

    private Transacao criarTransacao(
            YearMonth mes,
            int dia,
            String valor,
            TipoTransacao tipo,
            Categoria categoria,
            FormaPagamento formaPagamento,
            StatusTransacao status,
            String descricao,
            String observacoes,
            Usuario usuario
    ) {
        return Transacao.builder()
                .data(mes.atDay(Math.min(dia, mes.lengthOfMonth())))
                .valor(new BigDecimal(valor))
                .tipo(tipo)
                .categoria(categoria)
                .formaPagamento(formaPagamento)
                .status(status)
                .descricao(descricao)
                .observacoes(observacoes)
                .usuario(usuario)
                .build();
    }
}
