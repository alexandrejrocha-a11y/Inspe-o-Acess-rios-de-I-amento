package com.example.domain

/**
 * Normative safety checklist definitions tailored for each of the 11 lifting
 * and lashing equipment types. Each criterion defines whether non-conformance
 * triggers mandatory condemnation (isCritical = true) and whether a technical
 * measurement input (e.g., jaw opening in mm, broken wire count) is required.
 */
object ChecklistTemplates {

    fun getTemplateFor(type: MaterialType): List<ChecklistTemplateItem> = when (type) {
        MaterialType.CINTA_PLANA -> listOf(
            ChecklistTemplateItem(
                id = "cp_etiqueta",
                title = "Etiqueta de Identificação Legível",
                criteria = "Verificar presença e legibilidade da CMT (WLL), fabricante, lote, data e norma NBR 15637-1.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "cp_cortes",
                title = "Cortes nas Bordas ou Corpo",
                criteria = "Inspecionar todo o comprimento quanto a cortes longitudinais, transversais ou entalhes nas bordas.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "cp_costuras",
                title = "Integridade das Costuras de Carga",
                criteria = "Conferir costuras estruturais e dos olhais sem linhas rompidas, soltas ou desfiadas.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "cp_abrasao",
                title = "Abrasão Severa, Furos ou Desfiamento",
                criteria = "Avaliar desgaste superficial excessivo, furos ou redução superior a 10% da seção têxtil.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "cp_termico_quimico",
                title = "Danos Térmicos ou Ataque Químico",
                criteria = "Verificar sinais de queimaduras, respingos de solda, derretimento, rigidez ou manchas ácidas.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "cp_nos_contaminacao",
                title = "Ausência de Nós e Contaminação",
                criteria = "Garantir ausência de nós permanentes, torções ou impregnação severa por graxa, tinta ou cimento.",
                isCritical = false
            ),
            ChecklistTemplateItem(
                id = "cp_protecao_olhais",
                title = "Reforço / Proteção dos Olhais",
                criteria = "Checar integridade da luva de proteção nos pontos de contato com ganchos e manilhas.",
                isCritical = false
            )
        )

        MaterialType.CINTA_TUBULAR -> listOf(
            ChecklistTemplateItem(
                id = "ct_etiqueta",
                title = "Etiqueta e Código de Cores",
                criteria = "Confirmar etiqueta íntegra e legível (CMT, fabricante, rastreabilidade e norma NBR 15637-2).",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ct_capa_externa",
                title = "Integridade da Capa Protetora Externa",
                criteria = "Inspecionar 360° da manga externa contra rasgos, cortes ou exposição dos fios internos (alma).",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ct_nucleo_tato",
                title = "Verificação Tátil do Núcleo (Alma)",
                criteria = "Apalpar toda a circunferência buscando descontinuidades, caroços, afinamentos ou ruptura interna.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ct_termico_quimico",
                title = "Danos por Calor, Solda ou Químicos",
                criteria = "Avaliar sinais de fusão superficial, vidrificação das fibras ou degradação química.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ct_costura_capa",
                title = "Costura Longitudinal da Capa",
                criteria = "Verificar se a emenda/costura de fechamento da capa está fechada e sem abertura.",
                isCritical = false
            ),
            ChecklistTemplateItem(
                id = "ct_contaminacao",
                title = "Limpeza e Ausência de Nós",
                criteria = "Conferir ausência de nós ou acúmulo de partículas abrasivas/metálicas na capa.",
                isCritical = false
            )
        )

        MaterialType.MANILHA_CURVA -> listOf(
            ChecklistTemplateItem(
                id = "mc_marcacao",
                title = "Marcação Forjada em Alto Relevo",
                criteria = "Verificar WLL/CMT, fabricante, diâmetro nominal e código de rastreabilidade gravados no corpo.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mc_pino_rosca",
                title = "Pino Original e Rosca Íntegra",
                criteria = "Confirmar pino original da manilha, rosca sem espanamento e assentamento completo até o batente.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mc_travamento",
                title = "Porca e Cupilha / Contrapino",
                criteria = "Checar presença e integridade da porca e cupilha de travamento (em manilhas tipo parafuso/porca).",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mc_trincas_corrosao",
                title = "Ausência de Trincas, Entalhes ou Solda",
                criteria = "Inspecionar arco, olhais e pino contra trincas, fissuras, marcas de solda ou corrosão por pite.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mc_desgaste_arco",
                title = "Desgaste no Arco e Pino (< 10%)",
                criteria = "Medir o ponto de maior contato; redução de diâmetro igual ou superior a 10% reprova a peça.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Ø medido no pino/arco"
            ),
            ChecklistTemplateItem(
                id = "mc_abertura_olhais",
                title = "Abertura entre Olhais e Alinhamento",
                criteria = "Verificar ausência de abertura, empenamento ou torção do corpo em relação ao eixo do pino.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Abertura da boca"
            )
        )

        MaterialType.MANILHA_RETA -> listOf(
            ChecklistTemplateItem(
                id = "mr_marcacao",
                title = "Gravação de Capacidade e Rastreio",
                criteria = "Conferir WLL/CMT, marca do fabricante e código de lote forjados de forma legível no corpo.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mr_alinhamento_d",
                title = "Retilinidade do Corpo em 'D' e Olhais",
                criteria = "Verificar alinhamento coaxial dos furos dos olhais e ausência de abertura ou torção lateral.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mr_pino_integridade",
                title = "Pino sem Empenamento ou Desgaste (< 10%)",
                criteria = "Avaliar empenamento do pino e redução de seção no apoio central.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Ø medido no pino"
            ),
            ChecklistTemplateItem(
                id = "mr_rosca_assentamento",
                title = "Rosca e Travamento de Segurança",
                criteria = "Verificar engate suave da rosca, aperto firme e presença de contrapino/cupilha quando aplicável.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mr_trincas_calor",
                title = "Ausência de Trincas, Entalhes ou Aquecimento",
                criteria = "Checar sinais de superaquecimento, pontos de arco elétrico, cortes ou corrosão severa.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "mr_abertura_boca",
                title = "Medição de Abertura entre Olhais",
                criteria = "Registrar distância interna entre olhais para acompanhamento histórico de deformação.",
                isCritical = false,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Abertura interna"
            )
        )

        MaterialType.ANELAO -> listOf(
            ChecklistTemplateItem(
                id = "an_marcacao",
                title = "Identificação de Grau, WLL e Rastreio",
                criteria = "Confirmar marcação legível de grau do aço (G8/G10), fabricante, código de lote e WLL.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "an_deformacao",
                title = "Ausência de Alongamento ou Ovalização",
                criteria = "Verificar se o anelão mantém geometria simétrica sem achatamento, torção ou abertura.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "an_desgaste_secao",
                title = "Desgaste nos Pontos de Apoio (< 10%)",
                criteria = "Medir espessura na zona superior (gancho) e inferior (sub-elos); perda >= 10% condena o anelão.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Espessura mínima"
            ),
            ChecklistTemplateItem(
                id = "an_trincas_solda",
                title = "Ausência de Trincas, Sulcos ou Soldas",
                criteria = "Inspecionar toda a superfície, incluindo região da solda de fábrica, contra trincas ou entalhes.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "an_subelos",
                title = "Articulação dos Sub-Elos (se aplicável)",
                criteria = "Garantir que sub-elos de conjuntos múltiplos articulem livremente sem travamento ou desgaste excessivo.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "an_corrosao_termico",
                title = "Ausência de Corrosão Severa ou Dano Térmico",
                criteria = "Conferir ausência de oxidação profunda por pite ou descoloração por alta temperatura.",
                isCritical = false
            )
        )

        MaterialType.LINGA_CABO_ACO -> listOf(
            ChecklistTemplateItem(
                id = "lca_plaqueta",
                title = "Plaqueta Metálica de Identificação",
                criteria = "Verificar fixação e legibilidade (CMT em 0°/45°/60°, nº de pernas, Ø do cabo e código de rastreio).",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lca_arames_rompidos",
                title = "Contagem de Arames Rompidos (ISO 4309)",
                criteria = "Conferir limite máximo normativo (reprovar se > 6 arames em 6d ou > 3 em 1 perna).",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "un",
                measurementHint = "Nº arames em 6d"
            ),
            ChecklistTemplateItem(
                id = "lca_deformacoes",
                title = "Ausência de Dobras, Amassamento ou Gaiola",
                criteria = "Inspecionar toda a extensão contra gaiola de passarinho, nó, alma saltada ou esmagamento.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lca_presilhas_olhais",
                title = "Presilhas, Sapatilhos e Olhais",
                criteria = "Verificar presilhas prensadas sem trincas, desgaste ou escorregamento e sapatilhos bem assentados.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lca_diametro",
                title = "Redução de Diâmetro Nominal (< 5%)",
                criteria = "Medir o diâmetro em trechos críticos com paquímetro; redução >= 5% indica descarte.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Ø medido do cabo"
            ),
            ChecklistTemplateItem(
                id = "lca_ganchos_travas",
                title = "Ganchos Terminais e Travas de Segurança",
                criteria = "Checar abertura da garganta (<= 5%), desgaste na sela (< 10%) e fechamento pleno da trava.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lca_lubrificacao",
                title = "Lubrificação e Ausência de Corrosão",
                criteria = "Avaliar lubrificação protetiva e ausência de oxidação interna ou sinais de arco elétrico.",
                isCritical = false
            )
        )

        MaterialType.LINGA_CORRENTE -> listOf(
            ChecklistTemplateItem(
                id = "lc_plaqueta",
                title = "Plaqueta de Identificação Legível",
                criteria = "Confirmar Grau (G8/G10), diâmetro nominal, nº de pernas, CMT por ângulo e nº de série.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lc_alongamento",
                title = "Alongamento dos Elos (< 5%)",
                criteria = "Medir passo interno dos elos; alongamento >= 5% ou diferença visível entre pernas reprova a linga.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Passo medido"
            ),
            ChecklistTemplateItem(
                id = "lc_desgaste_interlink",
                title = "Desgaste entre Elos (< 10%)",
                criteria = "Medir diâmetro médio no ponto de contato entre elos adjacentes (reprovar se desgaste >= 10%).",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Ø médio no contato"
            ),
            ChecklistTemplateItem(
                id = "lc_trincas_torcao",
                title = "Ausência de Trincas, Entalhes ou Elos Travados",
                criteria = "Inspecionar cada elo verificando articulação livre, ausência de dobras, cortes ou trincas.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lc_elos_ligacao",
                title = "Elos de Ligação (Hammerlock) e Encurtadores",
                criteria = "Verificar pinos travados, ausência de folga excessiva e integridade do anelão superior.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lc_ganchos_trava",
                title = "Ganchos com Trava Funcional e Abertura <= 5%",
                criteria = "Checar travas de segurança, ausência de torção (> 10°) e integridade das pontas dos ganchos.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "lc_dano_termico",
                title = "Ausência de Superaquecimento ou Solda",
                criteria = "Confirmar ausência de descoloração térmica, respingos de solda ou corrosão severa.",
                isCritical = false
            )
        )

        MaterialType.CINTA_AMARRACAO -> listOf(
            ChecklistTemplateItem(
                id = "ca_etiqueta",
                title = "Etiqueta Azul / Identificação NBR 15883-2",
                criteria = "Verificar legibilidade de LC (Capacidade de Amarração), STF, SHF, comprimento e fabricante.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ca_cortes_bordas",
                title = "Cortes nas Bordas ou Rasgos (> 10% largura)",
                criteria = "Inspecionar toda a fita poliéster quanto a cortes nas bordas, perfurações ou rasgos transversais.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ca_costuras",
                title = "Costuras Estruturais e Alças dos Ganchos",
                criteria = "Conferir integridade das costuras junto aos terminais sem rompimento ou descosturamento.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ca_ganchos",
                title = "Ganchos Terminais (J / Delta / Garra)",
                criteria = "Checar ausência de abertura (> 5%), trincas, empenamento ou corrosão severa nos terminais.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ca_abrasao_quimico",
                title = "Abrasão, Ataque Químico, Calor ou Nós",
                criteria = "Avaliar desgaste acentuado nas fibras, queimaduras, contato químico ou nós na cinta.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "ca_cantoneiras",
                title = "Proteção de Cantos Vivos / Luvas",
                criteria = "Verificar disponibilidade e integridade de protetores contra arestas cortantes da carga.",
                isCritical = false
            )
        )

        MaterialType.TENSIONADOR_CINTA_AMARRACAO -> listOf(
            ChecklistTemplateItem(
                id = "tca_marcacao",
                title = "Marcação de LC / STF no Corpo da Catraca",
                criteria = "Verificar identificação legível da capacidade de amarração compatível com a cinta utilizada.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tca_engrenagens",
                title = "Rodas Dentadas / Engrenagens Íntegras",
                criteria = "Inspecionar todos os dentes quanto a quebras, desgaste excessivo, trincas ou desalinhamento.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tca_trava_mola",
                title = "Lingueta de Travamento e Mola de Retorno",
                criteria = "Acionar o gatilho verificando retorno firme da mola e travamento seguro sem escape.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tca_eixo_ranhurado",
                title = "Eixo Ranhurado (Carretel) sem Deformação",
                criteria = "Checar retilinidade do carretel, ausência de trincas na ranhura e folga excessiva no mancal.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tca_alavanca",
                title = "Alavanca e Estrutura do Corpo",
                criteria = "Verificar ausência de empenamento, rachaduras, soldas improvisadas ou pinos soltos.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tca_lubrificacao",
                title = "Funcionamento Livre e Ausência de Corrosão",
                criteria = "Confirmar curso suave de abertura/fechamento sem travamento por ferrugem ou sujeira.",
                isCritical = false
            )
        )

        MaterialType.CORRENTE_AMARRACAO -> listOf(
            ChecklistTemplateItem(
                id = "co_plaqueta",
                title = "Plaqueta de Amarração (LC / STF / Grau)",
                criteria = "Confirmar presença e legibilidade da plaqueta conforme NBR 15883-3 (LC, STF, Ø e rastreio).",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "co_alongamento",
                title = "Alongamento dos Elos (Limite <= 3%)",
                criteria = "Inspecionar e medir passo dos elos contra estiramento permanente por sobrecarga.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Passo do elo"
            ),
            ChecklistTemplateItem(
                id = "co_desgaste",
                title = "Desgaste entre Elos (< 10% do Ø nominal)",
                criteria = "Medir espessura na zona de atrito entre elos; desgaste >= 10% exige retirada de serviço.",
                isCritical = true,
                fieldType = ChecklistFieldType.MEASUREMENT,
                measurementUnit = "mm",
                measurementHint = "Ø medido do elo"
            ),
            ChecklistTemplateItem(
                id = "co_trincas_dobras",
                title = "Ausência de Trincas, Dobras ou Torções",
                criteria = "Verificar ausência de elos amassados, cortados, trincados ou com reparo por solda.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "co_ganchos_encurtador",
                title = "Ganchos de Engate e Encurtamento",
                criteria = "Conferir abertura dos ganchos, pinos de travamento e ausência de fissuras nas forquilhas.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "co_corrosao",
                title = "Ausência de Corrosão Profunda ou Dano Térmico",
                criteria = "Avaliar oxidação severa por pite ou sinais de exposição a alta temperatura.",
                isCritical = false
            )
        )

        MaterialType.TENSIONADOR_CORRENTE_AMARRACAO -> listOf(
            ChecklistTemplateItem(
                id = "tco_marcacao",
                title = "Marcação de LC, STF e Bitola Compatível",
                criteria = "Verificar capacidade nominal e faixa de diâmetro de corrente gravadas no corpo do esticador.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tco_fusos_roscas",
                title = "Fusos Roscados sem Empenamento ou Folga",
                criteria = "Inspecionar roscas esquerda/direita quanto a fios espanados, amassados, trincas ou torção.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tco_catraca_trava",
                title = "Mecanismo de Catraca e Lingueta Reversora",
                criteria = "Testar aperto e alívio verificando engate firme da catraca e trava anti-abertura funcional.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tco_ganchos_forquilha",
                title = "Ganchos / Forquilhas de Engate Íntegros",
                criteria = "Checar pinos de fixação, ausência de abertura excessiva (> 5%), trincas ou desgaste > 10%.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tco_batentes",
                title = "Batentes de Fim de Curso dos Fusos",
                criteria = "Confirmar presença dos limitadores mecânicos que impedem o desrosqueamento acidental total.",
                isCritical = true
            ),
            ChecklistTemplateItem(
                id = "tco_lubrificacao",
                title = "Lubrificação dos Fusos e Ausência de Corrosão",
                criteria = "Verificar movimento livre das roscas e proteção contra oxidação severa.",
                isCritical = false
            )
        )
    }
}
