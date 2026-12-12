package net.lycans.narutocraft.story;

import java.util.List;

/**
 * =========================================================================
 * CATÁLOGO DA HISTÓRIA PRINCIPAL (ADICIONE SEUS CAPÍTULOS AQUI)
 * =========================================================================
 * Como criar um novo capítulo:
 * 1) Adicione uma nova constante separada por vírgula.
 * 2) Aumente o "index" em sequência (0, 1, 2, 3...).
 * 3) Preencha título, arco, resumo, lista de objetivos e recompensas (AP / TP).
 * 4) Configure a regra de conclusão/entrega em StoryManager.java.
 */
public enum StoryChapter {

    CHAPTER_1(
            0,
            "Capítulo 1: Pequena travessura.",
            "Treinamento Genin",
            "Ajude naruto a conseguir tintas.",
            List.of(
                    "Obtenha 3 tintas vermelha",
                    "Obtenha 3 tintas amarela",
                    "Obtenha 3 tintas azul",
                    "Entregue as tintas ao Naruto"
            ),
            3,      // Recompensa em AP livres
            50      // Recompensa em TP (sem encarecer tpBoughtPoints)
    ),

    CHAPTER_2(
            1,
            "Capítulo 2: Primeiras Ferramentas",
            "Treinamento Genin",
            "Reúna suas ferramentas ninja básicas para se preparar para o exame genin",
            List.of(
                    "Obtenha 1 Kunai",
                    "Obtenha 5 Shurikens",
                    "Obtenha 3 Shurikens Gigantes"
            ),
            2,      // Recompensa em AP livres
            100     // Recompensa em TP (sem encarecer tpBoughtPoints)
    ),

    CHAPTER_3(
            2,
            "Capítulo 4: Exame Genin",
            "Treinamento Genin",
            "Como parte do treinamento, Iruka-sensei passou nosso exercicios diarios",
            List.of(
                    "100 golpes no boneco de treinamento",
                    "1000 blocos percorridos",
                    "20 golpes defendidos"
            ),
            2,      // Recompensa em AP livres
            100     // Recompensa em TP (sem encarecer tpBoughtPoints)
    ),

    CHAPTER_4(
            3,
            "Capitulo 3: Pergaminho Secreto",
            "Treinamento Genin",
            "Consiga o pergaminho secreto para ajudar a melhorar suas habilidades",
            List.of(
                    "Consiga 1 pergaminho secreto(clones)"
            ),
            5,
            100
    ),

    CHAPTER_5(
            4,
            "Capitulo 3: Derrotando Mizuki",
            "Treinamento Genin",
            "Mizuki enganou Naruto, agora precisa da minha ajuda para derrota-lo.",
            List.of(
                    "Derrote Mizuki"
            ),
            5,
            100
    );

    // =========================================================================
    // CAMPOS INTERNOS DO CAPÍTULO (NÃO PRECISA ALTERAR)
    // =========================================================================
    public final int index;
    public final String title;
    public final String arc;
    public final String summary;
    public final List<String> objectives;
    public final int rewardAp;
    public final int rewardTp;

    StoryChapter(
            int index,
            String title,
            String arc,
            String summary,
            List<String> objectives,
            int rewardAp,
            int rewardTp
    ) {
        this.index = index;
        this.title = title;
        this.arc = arc;
        this.summary = summary;
        this.objectives = objectives;
        this.rewardAp = Math.max(0, rewardAp);
        this.rewardTp = Math.max(0, rewardTp);
    }

    /**
     * Retorna o capítulo pelo índice sequencial, protegendo contra índices fora do intervalo.
     */
    public static StoryChapter byIndex(int idx) {
        StoryChapter[] all = values();
        if (all.length == 0) {
            throw new IllegalStateException("StoryChapter precisa ter pelo menos 1 capítulo.");
        }
        if (idx < 0) return all[0];
        if (idx >= all.length) return all[all.length - 1];
        return all[idx];
    }

    /**
     * Verifica se existe um próximo capítulo após o atual.
     */
    public boolean hasNext() {
        return this.index + 1 < values().length;
    }

    /**
     * Retorna o próximo capítulo da sequência.
     */
    public StoryChapter next() {
        return byIndex(this.index + 1);
    }
}