// import WorkoutCard from '../../components/workout/WorkoutCard'
import WorkoutCard from '../../components/workout/WorkoutCard';
import SubHeader from '../../components/header/subHeader/SubHeader';
import { useQuery } from '@tanstack/react-query';
import { getUserWorkouts } from '../../api';
import { useAuthStore } from '../../store/auth-store';
import { useNavigate } from 'react-router-dom';
import { useEffect } from 'react';

import './Workout.scss';

function Workouts() {
	const navigate = useNavigate();
	const user = useAuthStore((state) => state.user);

	useEffect(() => {
		if (!user) {
			navigate('/signin');
		}
	}, [user, navigate]);

	const { data, refetch } = useQuery({
		queryFn: () => getUserWorkouts({ userId: user?.userId }),
		queryKey: ['getUserWorkouts'],
	});

	return (
		<>
			<main className='container-workouts'>
				<SubHeader />
				<div className='workout-container'>
					{data?.map((workout, i) => (
						<WorkoutCard key={i} workout={workout} refetch={refetch} />
					))}
				</div>
			</main>
		</>
	);
}

export default Workouts;
