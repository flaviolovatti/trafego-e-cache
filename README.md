# Caderno de Tráfego e Cache

Este é um dos cadernos de estudo da [Trilha dos cadernos](https://flaviolovatti.github.io/), que diz por onde começar e onde um continua o outro.

O caminho da requisição até o dado, em três níveis: encaminhar, cachear e cache em escala, em Java puro e sem dependências. Cada exemplo tem:

- uma **demo executável** (`XxxDemo.java`) que roda as alternativas lado a lado e **falha** se qualquer afirmação dela deixar de valer;
- uma **página em `docs/`** com simulador interativo, diagramas, limites da técnica, técnicas vizinhas e perguntas de entrevista.

As páginas trazem cópias dos trechos marcados com `// <region>` nos arquivos Java, e o `scripts/check_docs.py` confere que as cópias continuam iguais ao código. Não há JUnit: a própria demo é o teste.

## Os três níveis

Estude na ordem: cada nível usa o que o anterior construiu. O [índice](https://flaviolovatti.github.io/trafego-e-cache/) mostra o que você domina ao fim de cada nível e guarda, no seu navegador, quais exemplos você já estudou.

1. **Encaminhar a requisição**: levar cada requisição a um servidor que responda rápido: escolher entre backends, saber quais existem e não pagar uma conexão nova a cada vez.
2. **Cachear**: guardar uma cópia perto de quem lê: decidir quem sai, quem merece entrar e como a cópia não fica velha demais.
3. **Cache em escala**: um nó de cache não basta: espalhar as chaves por um cluster e pôr cópias perto dos usuários no mundo todo.

Antes deste caderno, ajuda o [consistent hashing](https://flaviolovatti.github.io/replicacao-e-particionamento/nivel-1/01-consistent-hashing.html), a forma de dividir chaves que o cluster de cache usa. Depois dele, vêm o [circuit breaker](https://flaviolovatti.github.io/resiliencia/nivel-2/07-circuit-breaker.html) e o [backpressure](https://flaviolovatti.github.io/resiliencia/nivel-3/09-backpressure-load-shedding.html), para quando o outro lado está lento ou cheio, e a [latência de cauda](https://flaviolovatti.github.io/concorrencia-e-desempenho/nivel-3/07-tail-latency.html), que manda quando uma requisição toca muitos servidores.

## Como rodar

Requer JDK 25 ou mais recente. Não é preciso instalar o Maven: o wrapper (`./mvnw`) baixa a versão certa na primeira execução.

```bash
./mvnw -q compile exec:java                         # lista os exemplos
./mvnw -q compile exec:java -Dexec.args=3           # roda pelo número
./mvnw -q compile exec:java -Dexec.args=cdn         # ou pelo id
```

Ou gere o jar uma vez e rode direto:

```bash
./mvnw -q package
java -jar target/trafego-e-cache-1.0-SNAPSHOT.jar cdn
```

Na IDE, abra a pasta como projeto Maven (pelo `pom.xml`) e rode o `main` de qualquer `XxxDemo`. A saída das demos é em UTF-8; se os acentos saírem quebrados no terminal, rode com `-Dstdout.encoding=UTF-8`.

## Conferindo as páginas

As páginas são HTML estático, e os trechos de código e as saídas que elas mostram são cópias. Um script confere que elas continuam em dia com o código e entre si (Launcher, navegação, índice, README, links, regiões de código e saídas das demos):

```bash
python3 scripts/check_docs.py              # conferências estáticas
python3 scripts/check_docs.py --run        # também compila e compara as saídas mostradas com as das demos
python3 scripts/check_docs.py --siblings   # também os links para os outros cadernos, clonados ao lado
scripts/run_all.sh                         # roda todas as demos e falha se alguma der erro
```

O GitHub Actions (`.github/workflows/check.yml`) roda, a cada push, o `run_all.sh` e o `check_docs.py --run`. O `--siblings` precisa dos outros cadernos clonados ao lado e fica para rodar localmente.

## Exemplos

| # | Exemplo | Nível | Cenário | Código | Página |
|---|---|---|---|---|---|
| 01 | Load balancer | 1 · Encaminhar | Cinco estratégias de balanceamento comparadas por latência num simulador de filas | `loadbalancer` | [página](docs/nivel-1/01-load-balancer.html) |
| 02 | Service discovery e balanceamento global | 1 · Encaminhar | Instâncias que se registram, saem com drenagem e falham entre regiões | `discovery` | [página](docs/nivel-1/02-service-discovery.html) |
| 03 | Connection pooling e head-of-line blocking | 1 · Encaminhar | Conexões reaproveitadas, pool dimensionado e head-of-line blocking | `connectionpool` | [página](docs/nivel-1/03-connection-pooling.html) |
| 04 | Cache LRU | 2 · Cachear | Um cache de tamanho fixo com políticas de remoção e de escrita comparadas | `lru` | [página](docs/nivel-2/04-lru-cache.html) |
| 05 | W-TinyLFU e admissão de cache | 2 · Cachear | Políticas de admissão de cache em quatro traços de 1 milhão de acessos | `tinylfu` | [página](docs/nivel-2/05-tinylfu.html) |
| 06 | Consistência e invalidação de cache | 2 · Cachear | Por quanto tempo o cache mente depois de uma escrita | `invalidation` | [página](docs/nivel-2/06-cache-invalidation.html) |
| 07 | Cluster de cache distribuído | 3 · Em escala | Um cluster de 8 nós de cache na frente de um banco | `cachecluster` | [página](docs/nivel-3/07-cache-cluster.html) |
| 08 | CDN e cache na borda | 3 · Em escala | Conteúdo servido da borda, com TTL, stale e origin shield | `cdn` | [página](docs/nivel-3/08-cdn-edge-cache.html) |

O código de cada exemplo fica em `src/main/java/trafego/<pacote>`.

## Na prática

O [apis-trafego-e-resiliencia-exemplos](https://github.com/flaviolovatti/apis-trafego-e-resiliencia-exemplos) ([páginas](https://flaviolovatti.github.io/apis-trafego-e-resiliencia-exemplos/)) dá o passo seguinte: aplicações pequenas, mas completas, em Go, em que as técnicas deste caderno trabalham juntas sob carga e falha. Lá aparecem o cache LRU (04) e o W-TinyLFU (05) lado a lado sob uma varredura, a invalidação (06) com evento, TTL e lápides de versão, o cluster de cache (07) com hashing consistente e near cache, e a CDN (08) com revalidação, `stale-while-revalidate` e purga por tag, todos no catálogo com cache em camadas (01).

## Origem

Os oito exemplos vieram do system-design-learning, na reorganização por tema (antes 05, 46, 69, 09, 76, 77, 78 e 45).
