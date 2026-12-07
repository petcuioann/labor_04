package com.example.library.repository;

import com.example.library.model.Member;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

@Repository
@Profile("memory")
public class InMemoryMemberRepository extends InMemoryRepository<Member> {}
