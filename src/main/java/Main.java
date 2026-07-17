import DAO.User;
import mapper.UserMapper;
import utils.SqlSession;

import java.util.List;

void main() {
    SqlSession sqlSession;
    try {
        sqlSession = new SqlSession();
    } catch (Exception e) {
        throw new RuntimeException(e);
    }
    User user = sqlSession.getMapper(UserMapper.class).selectById(1);
    System.out.println(user.getId() + " " + user.getName());
   /*
    User user1 = new User();
    user1.setId(4);
    user1.setName("David");
    sqlSession.getMapper(UserMapper.class).insert(user1);
   */
    User user2 = new User();
    user2.setId(1);
    user2.setName("Alice");
    sqlSession.getMapper(UserMapper.class).updateById(user2);
    List<User> users = sqlSession.getMapper(UserMapper.class).selectList();
    users.forEach(u -> System.out.println(u.getId() + " " + u.getName()));
}
