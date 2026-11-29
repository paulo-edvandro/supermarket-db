# Evidências reais

Arquivos de texto capturados da execução local, sem senhas ou dados pessoais reais. Resultados consolidados e limitações em `../VALIDACAO.md`.

- `load-SMALL.txt`, `load-MEDIUM.txt`, `load-FULL.txt`: progresso, duração da carga, dez contagens e 22 verificações de integridade.
- `count-FULL.txt`: comando literal SELECT COUNT(*) FROM item_venda, resultado 10.000.000, banco, versão, porta e SHOW INDEX após os índices.
- `benchmark-*-before.txt` e `benchmark-*-after.txt`: consultas, SHOW INDEX, EXPLAIN/ANALYZE e todas as amostras; comparar medianas dentro do mesmo perfil.
- `indexes-FULL.txt`: confirmação dos três índices adicionais.
- `check-constraints-SMALL.txt`: erros esperados e restauração por rollback.
- `repeat-*.txt` e `validate-SMALL-final.txt`: repetição recusada e integridade preservada.
- `validate-SMALL.txt`: validação após separar auditoria e benchmark.
- `preflight-FULL.txt`: verificação do destino e recursos antes da carga.
- `build-final.txt` e `junit.txt`: construção e cinco testes aprovados no código final.
- `ranking-plan-*.txt` e `analyze-FULL.txt`: diagnóstico e plano executado da consulta global otimizada. Sua versão original foi interrompida; não há ganho percentual inventado.
- `queries-summary.txt`: onze consultas finais concluídas nos três perfis, igualdade com resultados anteriores SMALL/MEDIUM e resumos dos rankings/faturamentos.

Os logs originais estão em `/evidencias/`, ignorados pelo Git. Aqui ficam cópias pequenas e revisáveis em UTF-8, com finais de linha e espaços finais normalizados; os valores e resultados foram preservados. O aviso de recursos META-INF/MANIFEST.MF sobrepostos no empacotamento Maven é esperado no JAR com dependências; o manifesto principal é definido pelo shade plugin e o JAR foi executado nos testes reais.

A carga usa o gerador do commit b359fb3; medições FULL usam o ajuste e9f912c. Esse ajuste não modifica o gerador nem os dados, apenas evita repetir a auditoria completa dentro do benchmark. As medições SMALL/MEDIUM usam a versão anterior nas duas fases. Nenhuma comparação utiliza log de execução interrompida.
