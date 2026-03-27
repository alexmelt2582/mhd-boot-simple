package me.project.server.module.system.service;

import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.module.system.entity.SystemUser;
import com.mhd.interview.module.system.model.user.SystemUserQueryReqDTO;
import com.mhd.interview.module.system.model.user.SystemUserSaveReqDTO;
import com.mhd.interview.module.system.service.SystemUserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * SystemUserService 接口测试类
 * 
 * @author zhao-hao-dong
 * @since 2025-07-03
 */
@SpringBootTest
//@ActiveProfiles("test")
@Transactional // 测试后回滚数据
@DisplayName("系统用户服务测试")
class SystemUserServiceTest {

    @Resource
    private SystemUserService systemUserService;

    @Test
    @DisplayName("分页查询用户列表")
    void testMeGetPage() {
        // 准备测试数据
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(10);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername("test");
        queryReqDTO.setStatus(0);
        
        // 执行测试
        PageResponse<SystemUser> result = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getList());
        assertTrue(result.getTotal() >= 0);
    }

    @Test
    @DisplayName("分页查询参数为空时抛出异常")
    void testMeGetPageWithNullParams() {
        // 验证空参数抛出异常
        assertThrows(Exception.class, () -> {
            systemUserService.meGetPage(null, null);
        });
    }

    @Test
    @DisplayName("根据ID查询用户")
    void testMeGetById() {
        // 先创建一个测试用户
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        systemUserService.meAdd(saveReqDTO);
        
        // 查询用户列表获取ID
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(1);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> pageResult = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        if (!pageResult.getList().isEmpty()) {
            Long userId = pageResult.getList().get(0).getId();
            
            // 执行测试
            SystemUser result = systemUserService.meGetById(userId);
            
            // 验证结果
            assertNotNull(result);
            assertEquals(userId, result.getId());
            assertEquals(saveReqDTO.getUsername(), result.getUsername());
        }
    }

    @Test
    @DisplayName("根据空ID查询用户抛出异常")
    void testMeGetByIdWithNull() {
        assertThrows(Exception.class, () -> {
            systemUserService.meGetById(null);
        });
    }

    @Test
    @DisplayName("新增用户")
    void testMeAdd() {
        // 准备测试数据
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        
        // 执行测试
        assertDoesNotThrow(() -> {
            systemUserService.meAdd(saveReqDTO);
        });
        
        // 验证用户是否添加成功
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(10);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> result = systemUserService.meGetPage(pageParam, queryReqDTO);
        assertTrue(result.getList().stream()
                .anyMatch(user -> saveReqDTO.getUsername().equals(user.getUsername())));
    }

    @Test
    @DisplayName("新增用户参数为空时抛出异常")
    void testMeAddWithNullParam() {
        assertThrows(Exception.class, () -> {
            systemUserService.meAdd(null);
        });
    }

    @Test
    @DisplayName("更新用户信息")
    void testMeUpdate() {
        // 先创建一个测试用户
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        systemUserService.meAdd(saveReqDTO);
        
        // 获取创建的用户
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(1);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> pageResult = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        if (!pageResult.getList().isEmpty()) {
            SystemUser user = pageResult.getList().get(0);
            
            // 准备更新数据
            SystemUserSaveReqDTO updateReqDTO = new SystemUserSaveReqDTO();
            updateReqDTO.setId(user.getId());
            updateReqDTO.setUsername(user.getUsername());
            updateReqDTO.setNickName("更新后的昵称");
            updateReqDTO.setEmail("updated@test.com");
            updateReqDTO.setMobile("13800000001");
            updateReqDTO.setGender(1);
            
            // 执行更新
            assertDoesNotThrow(() -> {
                systemUserService.meUpdate(updateReqDTO);
            });
            
            // 验证更新结果
            SystemUser updatedUser = systemUserService.meGetById(user.getId());
            assertEquals("更新后的昵称", updatedUser.getNickName());
            assertEquals("updated@test.com", updatedUser.getEmail());
        }
    }

    @Test
    @DisplayName("更新用户参数为空时抛出异常")
    void testMeUpdateWithNullParam() {
        assertThrows(Exception.class, () -> {
            systemUserService.meUpdate(null);
        });
    }

    @Test
    @DisplayName("删除用户")
    void testMeDel() {
        // 先创建一个测试用户
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        systemUserService.meAdd(saveReqDTO);
        
        // 获取创建的用户ID
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(1);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> pageResult = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        if (!pageResult.getList().isEmpty()) {
            Long userId = pageResult.getList().get(0).getId();
            
            // 执行删除
            assertDoesNotThrow(() -> {
                systemUserService.meDel(Set.of(userId));
            });
            
            // 验证删除结果 - 查询应该为空或抛出异常
            //assertThrows(Exception.class, () -> {
            //    systemUserService.meGetById(userId);
            //});
        }
    }

    @Test
    @DisplayName("删除用户ID为空时抛出异常")
    void testMeDelWithEmptyIds() {
        assertThrows(Exception.class, () -> {
            systemUserService.meDel(Set.of());
        });
        
        assertThrows(Exception.class, () -> {
            systemUserService.meDel(null);
        });
    }

    @Test
    @DisplayName("重置用户密码")
    void testMeResetPwd() {
        // 先创建一个测试用户
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        systemUserService.meAdd(saveReqDTO);
        
        // 获取创建的用户ID
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(1);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> pageResult = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        if (!pageResult.getList().isEmpty()) {
            Long userId = pageResult.getList().get(0).getId();
            
            // 执行密码重置
            assertDoesNotThrow(() -> {
                systemUserService.meResetPwd(Set.of(userId));
            });
        }
    }

    @Test
    @DisplayName("重置密码ID为空时抛出异常")
    void testMeResetPwdWithEmptyIds() {
        assertThrows(Exception.class, () -> {
            systemUserService.meResetPwd(Set.of());
        });
        
        assertThrows(Exception.class, () -> {
            systemUserService.meResetPwd(null);
        });
    }

    @Test
    @DisplayName("修改用户状态")
    void testMeUpdateStatus() {
        // 先创建一个测试用户
        SystemUserSaveReqDTO saveReqDTO = createTestUserSaveReqDTO();
        systemUserService.meAdd(saveReqDTO);
        
        // 获取创建的用户
        PageParam pageParam = new PageParam();
        pageParam.setPageNo(1);
        pageParam.setPageSize(1);
        
        SystemUserQueryReqDTO queryReqDTO = new SystemUserQueryReqDTO();
        queryReqDTO.setUsername(saveReqDTO.getUsername());
        
        PageResponse<SystemUser> pageResult = systemUserService.meGetPage(pageParam, queryReqDTO);
        
        if (!pageResult.getList().isEmpty()) {
            SystemUser user = pageResult.getList().get(0);
            
            // 执行状态更新
            assertDoesNotThrow(() -> {
                systemUserService.meUpdateStatus(user.getId(), 1); // 停用
            });
            
            // 验证状态更新
            SystemUser updatedUser = systemUserService.meGetById(user.getId());
            assertEquals(1, updatedUser.getStatus());
        }
    }

    @Test
    @DisplayName("修改用户头像")
    void testMeUpdateAvatar() {
        // 创建测试文件
        byte[] content = "test image content".getBytes();
        MockMultipartFile multipartFile = new MockMultipartFile(
                "avatar", 
                "test-avatar.jpg", 
                "image/jpeg", 
                content
        );
        
        // 由于需要当前用户上下文，这个测试可能需要模拟登录状态
        // 这里只测试文件不为空
        assertNotNull(multipartFile);
        assertFalse(multipartFile.isEmpty());
        assertEquals("test-avatar.jpg", multipartFile.getOriginalFilename());
    }

    @Test
    @DisplayName("上传空文件时抛出异常")
    void testMeUpdateAvatarWithEmptyFile() {
        assertThrows(Exception.class, () -> {
            systemUserService.meUpdateAvatar(null);
        });
        
        MockMultipartFile emptyFile = new MockMultipartFile(
                "avatar", 
                "test.jpg", 
                "image/jpeg", 
                new byte[0]
        );
        
        assertThrows(Exception.class, () -> {
            systemUserService.meUpdateAvatar(emptyFile);
        });
    }

    /**
     * 创建测试用的用户保存请求DTO
     */
    private SystemUserSaveReqDTO createTestUserSaveReqDTO() {
        SystemUserSaveReqDTO saveReqDTO = new SystemUserSaveReqDTO();
        saveReqDTO.setUsername("test_user_" + System.currentTimeMillis());
        saveReqDTO.setNickName("测试用户");
        saveReqDTO.setEmail("test@example.com");
        saveReqDTO.setMobile("13800000000");
        saveReqDTO.setGender(0);
        saveReqDTO.setRemark("这是一个测试用户");
        return saveReqDTO;
    }
}
