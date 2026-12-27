const input_textarea = document.getElementById('cool-textarea');
const output_rows = document.getElementById('output-rows');

/**/

setInterval(refresh, 500);
var no_change = 0;
var max_no_change_refresh = 5;

function refresh() {
	getTimeline();
	getOutput();
}

/* CONTROLLERS */

// Effectue une requête GET pour obtenir les données en temps réel
function getTimeline() {
	/*
	we avoid actualizing too much if we don't input anything, 
	but we still actualize many times bcz of delay of actualization in the ES db
	which is not real time even if the processed is finished in java
	(might change with cache system though)
	*/
	if(no_change < max_no_change_refresh) { 
		fetch('/api/db/timeline?size=1000')
		.then(response => response.json())
		.then(data => {
			display_timeline(data);
		});
		no_change++;
	}
}

// Effectue une requête GET pour obtenir les données en temps réel
function getOutput() {
	if(no_change < max_no_change_refresh) {
		fetch('/api/io/output')
		.then(response => response.json())
		.then(data => {
			var state = data['state'];
			var presentContent = data['presentContent'];
			var validatedInput = data['validatedInput'];
			validatedInput = validatedInput.substring(0, validatedInput.length-presentContent.length);
			var futureContent = data['futureContent'];
			//
			if(state != 'WAITING') {
				no_change = 0;
			}
			//
			if(validatedInput != "" || presentContent != "") {
				// Create new elements
				var input_row = document.querySelector('.last-input-row');
				var output_row = document.querySelector('.last-output-row');
				var input_row_exists = !(input_row == null);
				var output_row_exists = !(output_row == null);
				if(input_row_exists && output_row_exists) {
					input_row.innerHTML = `${validatedInput}<b>${presentContent}</b>`;
					if(futureContent == '') output_row.innerHTML = `<i class="no_output">No future to show</i>`;
					else output_row.innerHTML = `<i>${futureContent}</i>`;
				}
			}
		});
		no_change++;
	}
}

// Effectue une requête POST pour ajouter de nouvelles données
function inputData() {
	if(input_textarea.value != "") {
		input_textarea.disabled = true;
		no_change = 0;
		//
		var input_row = document.querySelector('.last-input-row');
		if(input_row != null) input_row.className = "input-row";
		//
		var new_input_row = document.createElement('div');
		new_input_row.className = "input-row last-input-row";
		//
		var output_row = document.querySelector('.last-output-row');
		if(output_row != null) output_row.className = "output-row";
		//
		var new_output_row = document.createElement('div');
		new_output_row.className = "output-row last-output-row";
		//
		output_rows.insertBefore(new_output_row, output_rows.firstChild);
		output_rows.insertBefore(new_input_row, output_rows.firstChild);
		//
		fetch('/api/io/input', {
			method: 'POST',
			headers: {
				'Content-Type': 'application/json'
			},
			body: input_textarea.value
		})
		.then(response => response.json())
		.then(data => {
			input_textarea.value = "";
			input_textarea.disabled = false;
		})
		.catch(error => {
			console.error('Error adding data:', error);
		});
	}
}

function validateData() {
	no_change = 0;
	//
	fetch('/api/io/validate', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json'
		},
		body: ''
	})
	.then(() => {
		refresh();
	})
	.catch(error => {
		console.error('Error adding data:', error);
	});
}

function clearData() {
	no_change = 0;
	output_rows.innerHTML = '';
	graph_timeline.innerHTML = '';
	container_ensemble.innerHTML = '';
	container_cls.innerHTML = '';
	container_ratios.innerHTML = '';
	input_textarea.disabled = true;
	//
	fetch('/api/io/clear', {
		method: 'POST',
		headers: {
			'Content-Type': 'application/json'
		},
		body: ''
	})
	.then(() => {
		refresh();
		input_textarea.disabled = false;
	})
	.catch(error => {
		console.error('Error adding data:', error);
	});
}

/* EVENTS */

document.getElementById('send-input-button').addEventListener('click', function() {
	inputData();
});

input_textarea.addEventListener("keydown", function(event) {
	if (!event.shiftKey && event.key === "Enter") {
		event.preventDefault(); // Prevents textarea line break on Enter
		inputData();
	}
});

document.getElementById('reset_data').addEventListener('click', function() {
	clearData();
});

document.getElementById('validate_data').addEventListener('click', function() {
	validateData();
});