// Comportamentos comuns a todas as páginas
document.addEventListener('DOMContentLoaded', () => {

    // Linhas de tabela clicáveis
    document.querySelectorAll('.linha-clicavel').forEach(tr =>
        tr.addEventListener('click', () => window.location = tr.dataset.href));

    // Renderiza Markdown gerado pela IA (sanitizado contra XSS)
    document.querySelectorAll('[data-markdown]').forEach(el => {
        el.innerHTML = renderMarkdown(el.dataset.markdown);
    });

    // Chamadas à IA podem levar alguns segundos: mostra "processando" e evita duplo clique
    document.querySelectorAll('form.form-ia').forEach(form => {
        form.addEventListener('submit', () => {
            form.querySelectorAll('button').forEach(btn => {
                btn.disabled = true;
                btn.dataset.original = btn.innerHTML;
                btn.innerHTML = '<span class="spinner-border spinner-border-sm"></span> A IA está trabalhando...';
            });
        });
    });
});

function renderMarkdown(texto) {
    if (window.marked && window.DOMPurify) {
        return DOMPurify.sanitize(marked.parse(texto || ''));
    }
    const div = document.createElement('div');
    div.innerText = texto || '';
    return div.innerHTML;
}
