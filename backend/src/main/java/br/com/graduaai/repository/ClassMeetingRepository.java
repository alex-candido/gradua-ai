package br.com.graduaai.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.graduaai.model.Attempt;
import br.com.graduaai.model.ClassMeeting;

public interface ClassMeetingRepository extends JpaRepository<ClassMeeting, Long> {
	List<ClassMeeting> findByAttemptInOrderByWeekdayAscStartsAtAsc(Collection<Attempt> attempts);

	void deleteByAttempt(Attempt attempt);
}
