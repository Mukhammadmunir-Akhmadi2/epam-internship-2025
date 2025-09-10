import { Button, Form, Input, Modal, notification } from 'antd';

import './Modal.scss';
import dayjs from 'dayjs';
import { useMutation } from '@tanstack/react-query';
import { useAuthStore } from "../../store/auth-store";
import { leaveFeedback, getCoachDetails } from '../../api';
import { useState, useEffect, memo } from "react";
import { RxStar, RxStarFilled } from 'react-icons/rx';
import AavatarFeedback from "/assets/Aavatar-feedback.png";
import starIcon from "/assets/star.svg";

const FeedbackModal = memo(function FeedbackModal(props) {
  const { workout } = props;
  const [coach, setCoach] = useState("");
  const user = useAuthStore((state) => state.user);

  useEffect(() => {
    const fetchCoachData = async () => {
      try {
        const response = await getCoachDetails(workout.coachId);
        setCoach(response); // Set coach data to state
      } catch (error) {
        console.error("Error fetching coach data:", error);
      }
    };

    fetchCoachData();
  }, [workout.coachId]);

  const [starRating, setStarRating] = useState(0);
  const { mutate, isPending } = useMutation({
    mutationKey: "leave-feedback",
    mutationFn: (values) =>
      leaveFeedback({
        clientId: workout?.clientId,
        workoutId: workout?.workoutId,
        coachId: workout?.coachId,
        comment: values?.feedback,
        rating: starRating,
      }),
    onSuccess: () => {
      notification.success({
        message: "Feedback has been sent",
        description: "Thank you for your feedback",
      });
      props.onClose();
      props?.refetch();
    },
  });

  return (
    <Modal
      {...props}
      rootClassName="feedback-modal"
      title="Workout feedback"
      footer={null}
      confirmLoading={isPending}
    >
      <p className="feedback-moda__des">
        Please rate the Client's performance below{" "}
      </p>
      <div className="feedback-modal__heading">
        <div className="feedback-modal__profile">
          <div className="feedback-modal__profile-image">
            <img src={coach.imageUrl || AavatarFeedback} alt="" />
          </div>
          <div className="feedback-modal__profile-user">
            <div className="feedback-modal__profile-name">{coach?.name}</div>
            {user.role === "USER" ? null : (
              <div className="feedback-modal__profile-role">Client</div>
            )}
            <p className="feedback-modal__profile-summary">{coach?.summary}</p>
            <div
              style={{ fontSize: 14, display: "flex", alignItems: "center" }}
            >
              {coach?.rating?.toFixed(2)}
              <img
                style={{ height: 16, width: 16, marginLeft: 2 }}
                src={starIcon}
                alt="star icon"
              />
            </div>
          </div>
        </div>
        <div className="feedback-modal__info">
          <div className="feedback-modal__info-block">
            Type: <span>{workout?.activity}</span>
          </div>
          <div className="feedback-modal__info-block">
            Time: <span>{workout?.duration}h</span>
          </div>
          <div className="feedback-modal__info-block">
            Date:{" "}
            <span>{dayjs(workout?.dateTime).format("MMMM DD, HH:mm")}</span>
          </div>
        </div>
      </div>
      <div className="feedback-modal__rating">
        <div className="star-rating">
          {[1, 2, 3, 4, 5].map((star) => (
            <div key={star} onClick={() => setStarRating(star)}>
              {star <= starRating ? (
                <RxStarFilled className="star-rating-icon" />
              ) : (
                <RxStar className="star-rating-icon" />
              )}
            </div>
          ))}
          <div className="star-rating-stats">{starRating} / 5 stars</div>
        </div>
      </div>
      <Form layout="vertical" onFinish={mutate}>
        <Form.Item
          name="feedback"
          rules={[
            { required: true, message: "Please add your feedback" },
            { min: 10, message: "Feedback must be at least 10 characters" },
          ]}
        >
          <Input.TextArea
            placeholder="Add your comments"
            size="large"
            rows={4}
          />
        </Form.Item>
        <Button
          size="large"
          type="primary"
          htmlType="submit"
          className="feedback-modal__submit"
        >
          Submit feedback
        </Button>
      </Form>
    </Modal>
  );
});

export default FeedbackModal;
