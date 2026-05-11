package com.gerenciador.portifolio.enuns;

public enum StatusProjeto {

    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    public boolean podeTransicionarPara(StatusProjeto destino) {
        if (destino == CANCELADO) return true;

        StatusProjeto[] sequencia = {
                EM_ANALISE, ANALISE_REALIZADA, ANALISE_APROVADA,
                INICIADO, PLANEJADO, EM_ANDAMENTO, ENCERRADO
        };

        int origemIdx = -1;
        int destinoIdx = -1;

        for (int i = 0; i < sequencia.length; i++) {
            if (sequencia[i] == this)   origemIdx = i;
            if (sequencia[i] == destino) destinoIdx = i;
        }

        if (origemIdx == -1 || destinoIdx == -1) return false;

        return destinoIdx == origemIdx + 1;
    }

    public boolean impedeExclusao() {
        return this == INICIADO || this == EM_ANDAMENTO || this == ENCERRADO;
    }
}
