import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { PassunitsecurityEntryComponent } from './passunitsecurity-entry.component';

describe('PassunitsecurityEntryComponent', () => {
  let component: PassunitsecurityEntryComponent;
  let fixture: ComponentFixture<PassunitsecurityEntryComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ PassunitsecurityEntryComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PassunitsecurityEntryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
