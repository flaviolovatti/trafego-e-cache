package trafego;

import trafego.cachecluster.CacheClusterDemo;
import trafego.cdn.CdnDemo;
import trafego.connectionpool.ConnectionPoolDemo;
import trafego.discovery.DiscoveryDemo;
import trafego.invalidation.InvalidationDemo;
import trafego.loadbalancer.LoadBalancerDemo;
import trafego.lru.LruCacheDemo;
import trafego.tinylfu.TinyLfuDemo;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Ponto de entrada único para todos os exemplos, na ordem de estudo.
 *
 * <pre>
 *   Launcher            lista os exemplos
 *   Launcher 3          roda o exemplo pelo número
 *   Launcher cdn        roda o exemplo pelo id
 * </pre>
 *
 * Os exemplos estão em três níveis, e cada nível usa o que o anterior construiu:
 * 1 encaminhar a requisição, 2 cachear, 3 cache em escala.
 * Cada exemplo traz as alternativas lado a lado num pacote só, e cada demo tem o seu próprio {@code main}
 * e pode ser rodada direto pela IDE.
 * Para adicionar um exemplo novo: crie o pacote com a classe {@code XxxDemo} e registre uma linha em {@link #EXAMPLES}.
 */
public final class Launcher {

    @FunctionalInterface
    interface Demo {
        void run(String[] args) throws Exception;
    }

    record Example(String number, String id, String title, String doc, Demo demo) {
    }

    static final List<Example> EXAMPLES = List.of(
            // Nível 1 · Encaminhar a requisição
            new Example("01", "load-balancer", "Load balancer", "nivel-1/01-load-balancer.html", LoadBalancerDemo::main),
            new Example("02", "discovery", "Service discovery e balanceamento global", "nivel-1/02-service-discovery.html", DiscoveryDemo::main),
            new Example("03", "connection-pool", "Connection pooling e head-of-line blocking", "nivel-1/03-connection-pooling.html", ConnectionPoolDemo::main),
            // Nível 2 · Cachear
            new Example("04", "lru-cache", "Cache LRU", "nivel-2/04-lru-cache.html", LruCacheDemo::main),
            new Example("05", "tinylfu", "W-TinyLFU e admissão de cache", "nivel-2/05-tinylfu.html", TinyLfuDemo::main),
            new Example("06", "cache-invalidation", "Consistência e invalidação de cache", "nivel-2/06-cache-invalidation.html", InvalidationDemo::main),
            // Nível 3 · Cache em escala
            new Example("07", "cache-cluster", "Cluster de cache distribuído", "nivel-3/07-cache-cluster.html", CacheClusterDemo::main),
            new Example("08", "cdn", "CDN e cache na borda", "nivel-3/08-cdn-edge-cache.html", CdnDemo::main)
    );

    private Launcher() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            printList();
            return;
        }
        Optional<Example> found = find(args[0]);
        if (found.isEmpty()) {
            System.out.println("Exemplo não encontrado: " + args[0]);
            printList();
            System.exit(1);
        }
        Example e = found.get();
        System.out.printf("▶ %s %s  (página: docs/%s)%n", e.number(), e.title(), e.doc());
        e.demo().run(Arrays.copyOfRange(args, 1, args.length));
    }

    static Optional<Example> find(String key) {
        String k = key.toLowerCase();
        return EXAMPLES.stream()
                .filter(e -> e.number().equals(k) || e.id().equals(k) || String.valueOf(Integer.parseInt(e.number())).equals(k))
                .findFirst();
    }

    private static void printList() {
        System.out.println("Uso: Launcher <número|id>\n");
        for (Example e : EXAMPLES) {
            System.out.printf("  %s  %-20s %s%n", e.number(), e.id(), e.title());
        }
    }
}
