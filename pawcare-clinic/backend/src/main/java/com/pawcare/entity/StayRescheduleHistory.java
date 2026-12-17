package com.pawcare.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="stay_reschedule_history")
public class StayRescheduleHistory {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;
  @ManyToOne(fetch=FetchType.LAZY, optional=false)
  @JoinColumn(name="stay_id", nullable=false)
  private Stay stay;
  @Column(name="old_check_in_date", nullable=false)
  private LocalDate oldCheckInDate;
  @Column(name="new_check_in_date", nullable=false)
  private LocalDate newCheckInDate;
  @Column(name="notice_days", nullable=false)
  private Integer noticeDays;
  @Column(nullable=false)
  private Integer fee;
  @Column(name="rescheduled_at", nullable=false)
  private LocalDate rescheduledAt;
  @Column(name="created_sequence", nullable=false)
  private Long createdSequence;

  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public Stay getStay(){return stay;} public void setStay(Stay stay){this.stay=stay;}
  public LocalDate getOldCheckInDate(){return oldCheckInDate;} public void setOldCheckInDate(LocalDate oldCheckInDate){this.oldCheckInDate=oldCheckInDate;}
  public LocalDate getNewCheckInDate(){return newCheckInDate;} public void setNewCheckInDate(LocalDate newCheckInDate){this.newCheckInDate=newCheckInDate;}
  public Integer getNoticeDays(){return noticeDays;} public void setNoticeDays(Integer noticeDays){this.noticeDays=noticeDays;}
  public Integer getFee(){return fee;} public void setFee(Integer fee){this.fee=fee;}
  public LocalDate getRescheduledAt(){return rescheduledAt;} public void setRescheduledAt(LocalDate rescheduledAt){this.rescheduledAt=rescheduledAt;}
  public Long getCreatedSequence(){return createdSequence;} public void setCreatedSequence(Long createdSequence){this.createdSequence=createdSequence;}
}
