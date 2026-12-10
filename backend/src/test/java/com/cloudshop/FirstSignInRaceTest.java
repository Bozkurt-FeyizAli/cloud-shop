package com.cloudshop;

import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * On the very first sign-in the SPA calls /api/me and /api/cart at the same time.
 * Both must succeed even though both try to create the user row.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FirstSignInRaceTest {

    @Autowired MockMvc mvc;

    @RepeatedTest(5)
    void parallelFirstRequestsOfANewUserAllSucceed() throws Exception {
        String oid = UUID.randomUUID().toString();
        int n = 6;
        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> results = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            String path = (i % 2 == 0) ? "/api/me" : "/api/cart";
            results.add(pool.submit(() -> {
                start.await();
                return mvc.perform(get(path).with(jwt().jwt(j -> j.claim("oid", oid).claim("preferred_username", oid + "@test"))))
                        .andReturn().getResponse().getStatus();
            }));
        }
        start.countDown();
        for (Future<Integer> r : results) {
            assertThat(r.get(30, TimeUnit.SECONDS)).isEqualTo(200);
        }
        pool.shutdown();
    }
}
