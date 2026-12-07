package com.example.library.repository;

import com.example.library.model.Member;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("mysql")
public class MySqlMemberRepository extends JpaCrudRepositoryAdapter<Member> {
    public MySqlMemberRepository(JpaMemberRepository jpaRepository) { super(jpaRepository); }
}
