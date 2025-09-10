import { useMutation } from '@tanstack/react-query';
import { Modal, notification } from 'antd';
import { cancelWorkout } from '../../api';

import './Modal.scss';

function CancelModal(props) {
	const workout = props.workout;

	const { mutate, isPending } = useMutation({
		mutationKey: 'cancel-workout',
		mutationFn: () => cancelWorkout(workout.workoutId),
		onSuccess: () => {
			notification.success({
				message: 'Workout has been cancelled',
			});
			props.onClose();
			props?.refetch();
		},
	});

	return (
		<Modal
			{...props}
			cancelText='Resume Workout'
			cancelButtonProps={{
				size: 'large',
			}}
			okText='Cancel Workout'
			okButtonProps={{
				style: {
					color: '#222',
					fontWeight: 500,
					fontSize: 14,
				},
				size: 'large',
			}}
			title='Cancel Workout'
			rootClassName='cancel-modal'
			onOk={mutate}
			confirmLoading={isPending}
		>
			You’re about to mark this workout as canceled. Are you sure you want to
			cancel this session?
		</Modal>
	);
}

export default CancelModal;
