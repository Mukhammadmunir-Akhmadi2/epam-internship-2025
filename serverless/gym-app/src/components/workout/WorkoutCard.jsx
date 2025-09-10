import dayjs from 'dayjs';
import './WorkoutCard.scss';
import { Button } from 'antd';

import { PiCalendarCheck } from 'react-icons/pi';
import CancelModal from './CancelModal';
import { useState } from 'react';
import FeedbackModal from './FeedbackModal';

const statuses = {
	SCHEDULED: { color: '#4EB7FC', label: 'Scheduled', button: 'Cancel Workout' },
	IN_PROGRESS: {
		color: '#4EB7FC',
		label: 'In progress',
		button: 'Cancel Workout',
	},
	WAITING_FOR_FEEDBACK: {
		color: '#6C6F80',
		label: 'Waiting for feedback',
		button: 'Leave Feedback',
	},
	FINISHED: { color: '#FDD63B', label: 'Finished', button: null },
	CANCELLED: { color: '#FF4242', label: 'Cancelled', button: null },
};

function WorkoutCard({ workout, refetch }) {
	const [cancelModalOpen, setCancelModalOpen] = useState(false);
	const [feedbackModalOpen, setFeedbackModalOpen] = useState(false);
	return (
		<>
			<div className='workout__card'>
				<div className='workout__card__header'>
					<h2 className='workout__card__title'>{workout?.name}</h2>
					<div
						className='workout__card__status'
						style={{ background: statuses?.[workout?.state]?.color }}
					>
						{statuses?.[workout?.state]?.label}
					</div>
				</div>
				<p className='workout__card__description'>{workout?.description}</p>
				<div className='workout__card__schedule'>
					<div className='workout__card__schedule-icon'>
						<PiCalendarCheck />
					</div>
					<div className='workout__card__schedule-date'>
						{dayjs(workout?.dateTime).format('MMMM, DD HH:mm')}
					</div>
				</div>
				{statuses?.[workout?.state]?.button && (
					<Button
						className='workout__card__action'
						type='text'
						size='large'
						onClick={() =>
							workout?.state === 'WAITING_FOR_FEEDBACK'
								? setFeedbackModalOpen(true)
								: setCancelModalOpen(true)
						}
					>
						{statuses[workout?.state].button}
					</Button>
				)}
			</div>

			<CancelModal
				open={cancelModalOpen}
				size='large'
				onCancel={() => setCancelModalOpen(false)}
				onClose={() => setCancelModalOpen(false)}
				workout={workout}
				refetch={refetch}
			/>

			<FeedbackModal
				open={feedbackModalOpen}
				size='large'
				onCancel={() => setFeedbackModalOpen(false)}
				onClose={() => setFeedbackModalOpen(false)}
				workout={workout}
				refetch={refetch}
			/>
		</>
	);
}

export default WorkoutCard;
