import { Application } from 'express';
import axios from 'axios';

const API_BASE_URL = 'http://localhost:4000';

interface Task {
    id: number;
    title: string;
    description?: string;
    status: string;
    dueDateTime?: string;
}

export default function (app: Application): void {
    // List all tasks
    app.get('/tasks', async (req, res) => {
        try {
            const response = await axios.get<Task[]>(`${API_BASE_URL}/tasks`);
            res.render('tasks/list', { tasks: response.data });
        } catch (error) {
            console.error('Error fetching tasks:', error);
            res.render('tasks/list', { tasks: [], error: 'Unable to fetch tasks. Please try again later.' });
        }
    });

    // Show create task form
    app.get('/tasks/create', (req, res) => {
        res.render('tasks/create', {});
    });

    // Create a new task
    app.post('/tasks/create', async (req, res) => {
        try {
            const { title, description, status, dueDate, dueTime } = req.body;

            let dueDateTime = null;
            if (dueDate && dueTime) {
                dueDateTime = `${dueDate}T${dueTime}:00`;
            } else if (dueDate) {
                dueDateTime = `${dueDate}T00:00:00`;
            }

            await axios.post(`${API_BASE_URL}/tasks`, {
                title,
                description: description || null,
                status: status || 'TODO',
                dueDateTime,
            });

            res.redirect('/tasks');
        } catch (error) {
            console.error('Error creating task:', error);
            res.render('tasks/create', {
                error: 'Unable to create task. Please try again.',
                formData: req.body,
            });
        }
    });

    // View a single task
    app.get('/tasks/:id', async (req, res) => {
        try {
            const response = await axios.get<Task>(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.render('tasks/view', { task: response.data });
        } catch (error) {
            console.error('Error fetching task:', error);
            res.render('not-found', {});
        }
    });

    // Show edit status form
    app.get('/tasks/:id/edit-status', async (req, res) => {
        try {
            const response = await axios.get<Task>(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.render('tasks/edit-status', { task: response.data });
        } catch (error) {
            console.error('Error fetching task:', error);
            res.render('not-found', {});
        }
    });

    // Update task status
    app.post('/tasks/:id/edit-status', async (req, res) => {
        try {
            const { status } = req.body;
            await axios.put(`${API_BASE_URL}/tasks/${req.params.id}/status`, { status });
            res.redirect(`/tasks/${req.params.id}`);
        } catch (error) {
            console.error('Error updating task status:', error);
            const taskResponse = await axios.get<Task>(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.render('tasks/edit-status', {
                task: taskResponse.data,
                error: 'Unable to update status. Please try again.',
            });
        }
    });

    // Show delete confirmation
    app.get('/tasks/:id/delete', async (req, res) => {
        try {
            const response = await axios.get<Task>(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.render('tasks/delete-confirm', { task: response.data });
        } catch (error) {
            console.error('Error fetching task:', error);
            res.render('not-found', {});
        }
    });

    // Delete task
    app.post('/tasks/:id/delete', async (req, res) => {
        try {
            await axios.delete(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.redirect('/tasks');
        } catch (error) {
            console.error('Error deleting task:', error);
            const taskResponse = await axios.get<Task>(`${API_BASE_URL}/tasks/${req.params.id}`);
            res.render('tasks/delete-confirm', {
                task: taskResponse.data,
                error: 'Unable to delete task. Please try again.',
            });
        }
    });
}
