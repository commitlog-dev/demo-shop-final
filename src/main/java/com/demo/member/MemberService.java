package com.demo.member;

import com.demo.common.ApiException;
import com.demo.order.OrderMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class MemberService {

    private static final int CANCEL_LIMIT = 3;

    private final MemberMapper memberMapper;
    private final OrderMapper orderMapper;

    public MemberService(MemberMapper memberMapper, OrderMapper orderMapper) {
        this.memberMapper = memberMapper;
        this.orderMapper = orderMapper;
    }

    public MemberResponse signup(SignupRequest request) {
        // 아이디와 비밀번호는 영문·숫자·밑줄 4~20자
        boolean loginIdOk = Pattern.compile("^[A-Za-z0-9_-]{4,20}$").matcher(request.loginId()).matches();
        boolean passwordOk = Pattern.compile("^[A-Za-z0-9_-]{4,20}$").matcher(request.password()).matches();
        if (!loginIdOk || !passwordOk) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "아이디와 비밀번호는 영문·숫자 4~20자로 입력해 주세요.");
        }
        if (memberMapper.selectMemberByLoginId(request.loginId()) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }
        Member member = new Member(request.loginId(), hash(request.password()), request.name(), request.phone());
        memberMapper.insertMember(member);
        return findMember(member.getId());
    }

    public MemberResponse login(LoginRequest request) {
        Member member = memberMapper.selectMemberByLoginId(request.loginId());
        if (member == null || !member.getPasswordHash().equals(hash(request.password()))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 맞지 않습니다.");
        }
        return findMember(member.getId());
    }

    public MemberResponse findMember(Long id) {
        MemberResponse member = memberMapper.selectMember(id);
        if (member == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다.");
        }
        return member;
    }

    /** 취소를 너무 자주 한 회원은 더 취소할 수 없다. */
    public void checkCancelLimit(Long memberId) {
        int canceled = orderMapper.countCanceledByMember(memberId);
        if (canceled >= CANCEL_LIMIT) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "취소 가능 횟수를 넘었습니다.");
        }
    }

    private static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
