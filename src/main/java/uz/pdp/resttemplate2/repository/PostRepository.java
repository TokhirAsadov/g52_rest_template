package uz.pdp.resttemplate2.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uz.pdp.resttemplate2.entity.Post;

public interface PostRepository extends JpaRepository<Post, Integer> {
}
