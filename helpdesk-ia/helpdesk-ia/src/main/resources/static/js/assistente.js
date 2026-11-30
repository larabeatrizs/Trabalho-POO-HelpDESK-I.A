// Chat com o Copiloto (POST /api/assistente)
(() => {
    const CHAVE = 'helpdesk-conversa-id';
    const mensagens = document.getElementById('mensagens');
    const form = document.getElementById('formChat');
    const entrada = document.getElementById('entrada');
    const btnEnviar = document.getElementById('btnEnviar');

    function novoId() {
        return (crypto.randomUUID ? crypto.randomUUID() : String(Date.now()) + Math.random());
    }

    let conversaId = sessionStorage.getItem(CHAVE);
    if (!conversaId) {
        conversaId = novoId();
        sessionStorage.setItem(CHAVE, conversaId);
    }

    function adicionar(tipo, conteudoHtml) {
        const div = document.createElement('div');
        div.className = 'msg msg-' + tipo;
        div.innerHTML = '<div class="bolha"></div>';
        div.querySelector('.bolha').innerHTML = conteudoHtml;
        mensagens.appendChild(div);
        mensagens.scrollTop = mensagens.scrollHeight;
        return div;
    }

    function escapar(texto) {
        const d = document.createElement('div');
        d.innerText = texto;
        return d.innerHTML;
    }

    async function enviar(texto) {
        texto = texto.trim();
        if (!texto) return;
        adicionar('usuario', escapar(texto));
        entrada.value = '';
        entrada.disabled = btnEnviar.disabled = true;
        const digitando = adicionar('ia', '<span class="digitando"><span></span><span></span><span></span></span>');

        try {
            const resp = await fetch('/api/assistente', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({conversaId, mensagem: texto})
            });
            const dados = await resp.json();
            digitando.remove();
            if (resp.ok) {
                adicionar('ia', renderMarkdown(dados.resposta));
            } else {
                adicionar('erro', escapar(dados.erro || 'Erro ao falar com o assistente.'));
            }
        } catch (e) {
            digitando.remove();
            adicionar('erro', 'Falha de comunicação com o servidor.');
        } finally {
            entrada.disabled = btnEnviar.disabled = false;
            entrada.focus();
        }
    }

    form.addEventListener('submit', e => {
        e.preventDefault();
        enviar(entrada.value);
    });

    document.querySelectorAll('.sugestao').forEach(btn =>
        btn.addEventListener('click', () => enviar(btn.innerText)));

    document.getElementById('btnLimpar').addEventListener('click', async () => {
        await fetch('/api/assistente/' + encodeURIComponent(conversaId), {method: 'DELETE'});
        conversaId = novoId();
        sessionStorage.setItem(CHAVE, conversaId);
        mensagens.querySelectorAll('.msg:not(:first-child)').forEach(m => m.remove());
        entrada.focus();
    });
})();
