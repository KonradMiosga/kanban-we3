import { API_URL } from '../config/constants';

export const boardService = {
  async getAll() {
    const response = await fetch(`${API_URL}/boards`);
    if (!response.ok) throw new Error('Failed to fetch boards');
    return response.json();
  },

  async create(name) {
    const response = await fetch(`${API_URL}/boards`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name })
    });
    if (!response.ok) throw new Error('Failed to create board');
    return response.json();
  },

  async delete(boardId) {
    const response = await fetch(`${API_URL}/boards/${boardId}`, {
      method: 'DELETE'
    });
    if (!response.ok) throw new Error('Failed to delete board');
  }
};

export const columnService = {
  async getByBoard(boardId) {
    const response = await fetch(`${API_URL}/boards/${boardId}/columns`);
    if (!response.ok) throw new Error('Failed to fetch columns');
    return response.json();
  },

  async create(boardId, name) {
    const response = await fetch(`${API_URL}/boards/${boardId}/columns`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name })
    });
    if (!response.ok) throw new Error('Failed to create column');
    return response.json();
  }
};

export const taskService = {
  async create(columnId, title, description = '') {
    const response = await fetch(`${API_URL}/boardcolumns/${columnId}/tasks`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title, description, order: 0 })
    });
    if (!response.ok) throw new Error('Failed to create task');
    return response.json();
  },

  async update(taskId, title, description) {
    const response = await fetch(`${API_URL}/tasks/${taskId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title, description, order: 0 })
    });
    if (!response.ok) throw new Error('Failed to update task');
    return response.json();
  },

  async delete(taskId) {
    const response = await fetch(`${API_URL}/tasks/${taskId}`, {
      method: 'DELETE'
    });
    if (!response.ok) throw new Error('Failed to delete task');
  },

  async move(taskId, targetColumnId) {
    const response = await fetch(`${API_URL}/tasks/${taskId}/move/${targetColumnId}`, {
      method: 'PUT'
    });
    if (!response.ok) throw new Error('Failed to move task');
    return response.json();
  }
};
