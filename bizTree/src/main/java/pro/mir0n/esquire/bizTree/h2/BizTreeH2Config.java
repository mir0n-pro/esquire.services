/*
 *  Esquire frameworks (tm)
 *  BizTree service
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 03/20/2026 mir0n  created: H2 cache configuration; BizTreeCacheSql and cacheJdbcTemplate beans
 *                   explicit HikariCP pool config (pool-name, max-size, min-idle, timeouts)
 * 03/26/2026 mir0n  delete-node SQL property wired into BizTreeCacheSql.Repo
 * 04/02/2026 mir0n  added 3 Repo queries:  moveNode, moveAcctLink, findFolderPks
 * 05/14/2026 mir0n  select-subtree SQL property wired into BizTreeCacheSql.Repo
 * 05/20/2026 mir0n  Taijitu refactor (v1.2.5): build per-table CacheSqlSet bean via
 *                   CacheSqlSet.forTable (biztree.cache.table, default ESQ_TREE);
 *                   cacheJdbcTemplate + DDL executed from the resolved set
 * 05/23/2026 mir0n  wired the clear-all + checksum SQL properties into BizTreeCacheSql.Repo
 * 06/02/2026 mir0n  cacheTransactionTemplate bean (DataSourceTransactionManager over the cache
 *                   DataSource) so the monad can batch event applies in one transaction
 * 06/29/2026 mir0n  biztree.h2.query-timeout-s @Value: when > 0 sets the cache JdbcTemplate setQueryTimeout (the
 *                   H2 cache surface of the request-path cap); 0 = uncapped (pre-HA default) (R6)
 * 08/11/2026 mir0n  v1.2.12 -- the three change-number statements resolved from the properties into the SQL
 *                   set
 * 08/26/2026 mir0n  reads biztree.cache.sql.repo.find-path-scoped into the SQL set
 * 12/13/2026 mir0n  v2.0.5 -- reads biztree.cache.sql.repo.move-biz-link in place of move-acct-link
 * 12/27/2026 mir0n  v2.0.7 -- reads biztree.cache.sql.repo.drop-usr-links, move-usr-links and move-links-of into the
 *                   SQL set
 * 12/28/2026 mir0n  v2.0.7 -- reads biztree.cache.sql.repo.insert-link into the SQL set
 */
package pro.mir0n.esquire.bizTree.h2;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pro.mir0n.esquire.bizTree.cache.BizTreeCacheSql;
import pro.mir0n.esquire.bizTree.cache.CacheSqlSet;

/**
 * H2-specific configuration for the in-memory tree cache.
 * Active when profile cache-h2 is active (BIZTREE_CACHE_VENDOR=cache-h2).
 *
 * Loads h2-cache-sql.properties and provides BizTreeCacheSql and cacheJdbcTemplate beans.
 * A different embedded DB vendor would provide its own *Config class with its own
 * properties file -- no changes to the cache package required.
 */
@Configuration
@Profile("cache-h2")
@PropertySource("classpath:META-INF/h2-cache-sql.properties")
public class BizTreeH2Config {

    @Value("${biztree.h2.url:jdbc:h2:mem:biztree;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE}")
    private String  h2Url;
    @Value("${biztree.cache.table:ESQ_TREE}")
    private String  cacheTable;
    @Value("${biztree.h2.pool.pool-name:biztree-h2-cache}")
    private String  poolName;
    @Value("${biztree.h2.pool.maximum-pool-size:10}")
    private int     maximumPoolSize;
    @Value("${biztree.h2.pool.minimum-idle:10}")
    private int     minimumIdle;
    @Value("${biztree.h2.pool.connection-timeout:5000}")
    private long    connectionTimeout;
    @Value("${biztree.h2.pool.max-lifetime:1800000}")
    private long    maxLifetime;
    @Value("${biztree.h2.pool.idle-timeout:600000}")
    private long    idleTimeout;
    // Per-service cap on each cache query (JDBC setQueryTimeout): 0 (the default) leaves it uncapped (pre-HA).
    // The H2 cache surface of the request-path query timeout -- the in-memory cache replies fast, so this is
    // a guard against a pathological cache statement, not a tuning knob.
    @Value("${biztree.h2.query-timeout-s:0}")
    private int     queryTimeoutSeconds;

    @Bean
    public BizTreeCacheSql bizTreeCacheSql(Environment env) {
        return new BizTreeCacheSql(
                new BizTreeCacheSql.Ddl(
                        env.getRequiredProperty("biztree.cache.sql.ddl.create-table"),
                        env.getRequiredProperty("biztree.cache.sql.ddl.create-index-parent"),
                        env.getRequiredProperty("biztree.cache.sql.ddl.create-index-entity-pk")
                ),
                new BizTreeCacheSql.Repo(
                        env.getRequiredProperty("biztree.cache.sql.repo.select-cols"),
                        env.getRequiredProperty("biztree.cache.sql.repo.select-one"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-root"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-nodes"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-path"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-path-scoped"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-by-entity-id"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-by-name-kind"),
                        env.getRequiredProperty("biztree.cache.sql.repo.update-node"),
                        env.getRequiredProperty("biztree.cache.sql.repo.delete-node"),
                        env.getRequiredProperty("biztree.cache.sql.repo.move-node"),
                        env.getRequiredProperty("biztree.cache.sql.repo.move-biz-link"),
                        env.getRequiredProperty("biztree.cache.sql.repo.drop-usr-links"),
                        env.getRequiredProperty("biztree.cache.sql.repo.move-usr-links"),
                        env.getRequiredProperty("biztree.cache.sql.repo.move-links-of"),
                        env.getRequiredProperty("biztree.cache.sql.repo.insert-link"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-folder-pks"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-subtree"),
                        env.getRequiredProperty("biztree.cache.sql.repo.clear-all"),
                        env.getRequiredProperty("biztree.cache.sql.repo.checksum"),
                        env.getRequiredProperty("biztree.cache.sql.repo.find-change-numbers"),
                        env.getRequiredProperty("biztree.cache.sql.repo.stamp-entity-change-no"),
                        env.getRequiredProperty("biztree.cache.sql.repo.stamp-path-change-no")
                ),
                new BizTreeCacheSql.Loader(
                        env.getRequiredProperty("biztree.cache.sql.loader.insert-node"),
                        env.getRequiredProperty("biztree.cache.sql.loader.update-path"),
                        env.getRequiredProperty("biztree.cache.sql.loader.select-paths")
                )
        );
    }

    @Bean
    public CacheSqlSet cacheSqlSet(BizTreeCacheSql templates) {
        return CacheSqlSet.forTable(templates, cacheTable);
    }

    @Bean("cacheJdbcTemplate")
    public JdbcTemplate cacheJdbcTemplate(CacheSqlSet sql) {
        HikariDataSource ds = new HikariDataSource();
        ds.setPoolName(poolName);
        ds.setJdbcUrl(h2Url);
        ds.setDriverClassName("org.h2.Driver");
        ds.setMaximumPoolSize(maximumPoolSize);
        ds.setMinimumIdle(minimumIdle);
        ds.setConnectionTimeout(connectionTimeout);
        ds.setMaxLifetime(maxLifetime);
        ds.setIdleTimeout(idleTimeout);
        JdbcTemplate jt = new JdbcTemplate(ds);
        if (queryTimeoutSeconds > 0) {
            jt.setQueryTimeout(queryTimeoutSeconds);
        }
        jt.execute(sql.createTable());
        jt.execute(sql.createIndexParent());
        jt.execute(sql.createIndexEntityPk());
        return jt;
    }

    /**
     * Transaction template over the cache DataSource. The monad's bulk worker uses it to apply a
     * batch of broadcast events in ONE transaction (one commit instead of one-per-event) -- the
     * cacheJdbcTemplate writes inside join the thread-bound connection via Spring datasource
     * synchronization. Bound to the SAME DataSource the cacheJdbcTemplate uses; safe for both monads
     * since the synchronization is thread-bound and each monad drains on its own worker thread.
     */
    @Bean
    public TransactionTemplate cacheTransactionTemplate(@Qualifier("cacheJdbcTemplate") JdbcTemplate cacheJdbcTemplate) {
        return new TransactionTemplate(new DataSourceTransactionManager(cacheJdbcTemplate.getDataSource()));
    }
}
